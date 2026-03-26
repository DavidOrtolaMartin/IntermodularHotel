package app.views;

import java.awt.Dimension;
import java.awt.Font;
import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public class TablePrinter {
	private static final int FONT_SIZE = 14;
	//private static final int TITLE_FONT_SIZE = 14;
	private static final int TABLE_FONT_SIZE = 14;
	
	private static final int COLUMN_WIDTH = 200;
	private static final int ROW_HEIGHT = 22;
	
	private static final int MAX_TABLE_WIDTH = 1280;
	private static final int MAX_TABLE_HEIGHT = 33 * ROW_HEIGHT;
	
    // ------------------------------------------------------------------------
    // MOSTRAR TABLAS EN DIÁLOGOS
    // ------------------------------------------------------------------------
	
	/**
	 * Muestra en un cuadro de diálogo los datos de un array de objetos
	 * formateados como tabla, aplicando un filtro de campos:
	 * - "only": incluye únicamente los campos indicados.
	 * - "except": excluye los campos indicados.
	 */
	public static void showInDialog(Object[] objects, String filterMode, String[] fieldNames, String titulo) {
		JTable table = toTable(objects, filterMode, fieldNames);
		formatTable(table, COLUMN_WIDTH, ROW_HEIGHT, MAX_TABLE_WIDTH, MAX_TABLE_HEIGHT);
  
		JScrollPane tableSP = new JScrollPane(
			table,
			JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
			JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
		);
		
		JLabel tituloLabel = new JLabel(titulo, JLabel.CENTER);
		tituloLabel.setFont(new Font("Arial", Font.BOLD, FONT_SIZE));

		Object[] objs = {tituloLabel, tableSP};
		
		JOptionPane.showMessageDialog(null, objs, titulo, JOptionPane.PLAIN_MESSAGE);
	}
	
	/**
	 * Muestra en un cuadro de diálogo los datos de un array de objetos
	 * formateados como una tabla, con un título opcional.
	 */
	public static void showInDialog(Object[] objects, String titulo) {
		showInDialog(objects, "except" , new String[0], titulo);
	}
	
    // ------------------------------------------------------------------------
    // CONVERSIÓN A JTABLE
    // ------------------------------------------------------------------------
	
	/**
	 * Convierte un array de objetos en una JTable, mostrando solo los campos
	 * indicados mediante los modos de filtrado:
	 * - "only": incluye únicamente los campos especificados.
	 * - "except": excluye los campos especificados.
	 */
	public static JTable toTable(Object[] objects, String filterMode, String[] fieldNames) {

		if(objects == null) {
			throw new NullPointerException("El parámetro es null");
		}
		if(!objects.getClass().isArray()) {
			throw new IllegalArgumentException("El parámetro no es un array");
		}
	    if (objects.length == 0) {
	    	//throw new IllegalArgumentException("La lista está vacía");
	    	return new JTable();
	    }
		
	    List<Field> fields = getFilteredFields(objects[0].getClass(), filterMode, fieldNames);

		// Dimensiones de la tabla. Filas sin objetos null
		int rows;
		for(rows=0; rows<objects.length; rows++) {
			if(objects[rows]==null) {
				break;
			}
		}
		int columns = fields.size();
		
		DefaultTableModel model = new DefaultTableModel();
		for(Field field : fields) {
			String fieldName = field.getName();
			model.addColumn(fieldName.toUpperCase());
		}

		for (int i=0; i<rows; i++) {
			Object [] row = new Object[columns];
			for (int j=0;j<columns;j++) {
				try {
					row[j] = fields.get(j).get(objects[i]);
				} catch (IllegalAccessException e) {
					throw new RuntimeException("No se pudo acceder al campo " + fields.get(j).getName(), e);
				}
			}
			model.addRow(row);
		}
		
		return new JTable(model);
	}
	
	/**
	 * Convierte un array de objetos en una JTable mostrando todos sus campos.
	 */
	public static JTable toTable(Object[] objects) {
		return toTable(objects, "except", new String[0]);
	}
	
	/**
	 * Convierte un ResultSet en una JTable mostrando todas sus filas y columnas.
	 * El ResultSet debe ser de tipo scrollable para poder recorrerlo correctamente.
	 */
	public JTable convertResultSetToTable (ResultSet rs) throws SQLException {
		if(rs==null)
			return null;
		if(rs.getType()==ResultSet.TYPE_FORWARD_ONLY)
			throw new IllegalArgumentException ("El ResultSet debe ser \"scrollable\"");
		rs.beforeFirst();
		DefaultTableModel model = new DefaultTableModel();
		int columns = rs.getMetaData().getColumnCount();
		for (int j=1; j<=columns; j++) 
			model.addColumn(rs.getMetaData().getColumnName(j).toUpperCase());

		while(rs.next()) {
			Object [] row = new Object[columns];
			for (int j=1;j<=columns;j++) {
				//row[j-1] = rs.getString(j);
				row[j-1] = rs.getObject(j);
			}
			model.addRow(row);
		}
		JTable table = new JTable(model);
		rs.beforeFirst();
		return table;
	}
	
	/**
	 * Aplica formato y tamaño a una JTable, asignando anchos y altos fijos
	 * y usando renderizadores para números decimales, fechas, horas y fechas completas.
	 */
	public static void formatTable(JTable table, int columnWidth, int rowHeight, int maxWidth, int maxHeight) {
		if (table == null)
			return;

		Font tableHeaderFont = new Font("Arial", Font.BOLD, TABLE_FONT_SIZE);
		Font tableBodyFont = new Font("Arial", Font.PLAIN, TABLE_FONT_SIZE);

		table.getTableHeader().setFont(tableHeaderFont);
		table.setFont(tableBodyFont);
		table.setDefaultEditor(Object.class, null);

		TableColumnModel columnModel = table.getColumnModel();

		// Crear un renderizador personalizado para números
		DefaultTableCellRenderer numericRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;
			private final DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

			@Override
			protected void setValue(Object value) {
				if (value instanceof Float || value instanceof Double) {
					value = decimalFormat.format(value);
				}
				super.setValue(value);
			}
		};

		// Crear un renderizador personalizado para fechas y horas
		DefaultTableCellRenderer dateTimeRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
			private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

			@Override
			protected void setValue(Object value) {
				if (value instanceof LocalDate) {
					value = dateFormatter.format((LocalDate) value);
				} else if (value instanceof LocalTime) {
					value = timeFormatter.format((LocalTime) value);
				} else if (value instanceof LocalDateTime) {
					value = dateTimeFormatter.format((LocalDateTime) value);
				}
				super.setValue(value);
			}
		};

		// Establecer los renderizadores de celda
		numericRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
		dateTimeRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

		for (int j = 0; j < columnModel.getColumnCount(); j++) {
			Object value = table.getValueAt(0, j);

			if (value == null)
				continue;

			Class<?> fieldType = value.getClass();
			TableColumn column = columnModel.getColumn(j);

			if (Number.class.isAssignableFrom(fieldType) || fieldType.isPrimitive() && (fieldType == int.class
					|| fieldType == double.class || fieldType == float.class || fieldType == long.class)) {
				column.setCellRenderer(numericRenderer);
			} else if (fieldType == LocalDate.class || fieldType == LocalTime.class
					|| fieldType == LocalDateTime.class) {
				column.setCellRenderer(dateTimeRenderer);
			}
		}

		int tableWidth = columnModel.getColumnCount() * columnWidth;
		table.setRowHeight(rowHeight);
		int tableHeight = table.getRowCount() * rowHeight;
		table.setPreferredSize(new Dimension(tableWidth, tableHeight));

		table.setPreferredScrollableViewportSize(
				new Dimension(Math.min(maxWidth, tableWidth), Math.min(maxHeight, tableHeight)));
	}

	// ------------------------------------------------------------------------
    // CONVERSIÓN A TEXTO (TABLAS ASCII)
    // ------------------------------------------------------------------------
	
	/**
	 * Genera una tabla en texto a partir de un array de objetos,
	 * usando un ancho fijo de columna para todos los campos.
	 */
	public static String toTableString(Object[] objects, int columnWidth) {
	    if (objects == null) {
	        throw new IllegalArgumentException("El parámetro 'objects' no debe ser null. Proporcione un array válido de objetos.");
	    }
	    
		String filterMode = "except";
		String[] fieldNames = new String[0];
		
		List<Field> fields = getFilteredFields(objects[0].getClass(), filterMode, fieldNames);
		
		int[] columnWidths = new int[fields.size()];
		Arrays.fill(columnWidths, columnWidth); 
		
		return toTableString(objects, fields, columnWidths);
	}
	
	/**
	 * Genera una tabla en texto a partir de un array de objetos,
	 * usando anchos de columna independientes para cada campo.
	 */
	public static String toTableString(Object[] objects, int[] columnWidths) {
	    if (objects == null) {
	        throw new IllegalArgumentException("El parámetro 'objects' no debe ser null. Proporcione un array válido de objetos.");
	    }
	    
		List<Field> fields = getFilteredFields(objects[0].getClass(), "except", new String[0]);
		
		return toTableString(objects, fields, columnWidths);
	}
	
	/**
	 * Genera una tabla en texto a partir de un array de objetos,
	 * filtrando campos mediante los modos "only" y "except"
	 * y usando un ancho fijo de columna.
	 */
	public static String toTableString(Object[] objects, String filterMode, String[] fieldNames, int columnWidth) {
	    if (objects == null) {
	        throw new IllegalArgumentException("El parámetro 'objects' no debe ser null. Proporcione un array válido de objetos.");
	    }
	    
		List<Field> fields = getFilteredFields(objects[0].getClass(), filterMode, fieldNames);
		
		int[] columnWidths = new int[fields.size()];
		Arrays.fill(columnWidths, columnWidth); 
		
		return toTableString(objects, fields, columnWidths);
	}
	
	/**
	 * Genera una tabla en texto a partir de un array de objetos,
	 * filtrando campos mediante los modos:
	 * - "only": incluye solo los indicados.
	 * - "except": excluye los indicados.
	 * Usa anchos de columna personalizados.
	 */
	public static String toTableString(Object[] objects, String filterMode, String[] fieldNames, int[] columnWidths) {
	    if (objects == null) {
	        throw new IllegalArgumentException("El parámetro 'objects' no debe ser null. Proporcione un array válido de objetos.");
	    }
	    
		List<Field> fields = getFilteredFields(objects[0].getClass(), filterMode, fieldNames);
		
		return toTableString(objects, fields, columnWidths);
	}
	
	/**
	 * Genera una representación en texto de una tabla a partir de un array de objetos,
	 * usando los campos indicados y anchos de columna personalizados.
	 */
	private static String toTableString(Object[] objects, List<Field> fields, int[] columnWidths) {

	    if (objects == null) {
	        throw new IllegalArgumentException("El parámetro 'objects' no debe ser null. Proporcione un array válido de objetos.");
	    }
	    
	    if (objects.length == 0) {
	    	return "La lista está vacía";
	    }

	    if (columnWidths == null) {
	        throw new IllegalArgumentException("El parámetro 'columnWidths' no debe ser null. Proporcione un array de anchos para las columnas.");
	    }
	    
	    if (columnWidths.length != fields.size()) {
	        throw new IllegalArgumentException("Debe proporcionar el ancho todas las columnas.");
	    }
		
		// Dimensiones de la tabla
		int rows;
		for(rows=0; rows<objects.length; rows++) {
			if(objects[rows]==null) {
				break;
			}
		}
		int columns = fields.size();

		// Nombres y tipos de las columnas
		// El tipo se usa para dar formato a los datos
		List<String> columnNames = new ArrayList<>(columns);
		List<String> columnFormats = new ArrayList<>(columns);
		List<String> headerFormats = new ArrayList<>(columns);
		
		for (int j = 0; j < columns; j++) {
			columnNames.add(fields.get(j).getName().toUpperCase());
			
			Class<?> fieldType = fields.get(j).getType();
			if (fieldType == int.class || fieldType == long.class || fieldType == Integer.class
					|| fieldType == Long.class) {
				columnFormats.add("%" + columnWidths[j] + "d");
			} else if (fieldType == float.class || fieldType == double.class || fieldType == Float.class
					|| fieldType == Double.class) {
				columnFormats.add("%" + columnWidths[j] + ".2f");
			} else {
				columnFormats.add("%-" + columnWidths[j] + "s");
			}
			
			headerFormats.add("%-" + columnWidths[j] + "s");
		}

		StringBuilder sb = new StringBuilder();

		// Bordes horizontales
		String[] horizontalCellBorders = new String[columns];
		for (int j = 0; j < columns; j++) {
			horizontalCellBorders[j] = "─".repeat(columnWidths[j] + 2);
		}

		// Borde superior de la tabla
		sb.append("┌");
		for (int j = 0; j < columns - 1; j++) {
			sb.append(horizontalCellBorders[j]).append("┬");
		}
		sb.append(horizontalCellBorders[columns - 1]).append("┐\n");

		// Encabezado
		for (int j = 0; j < columns; j++) {
			String formattedField = String.format(headerFormats.get(j), columnNames.get(j));
			if (formattedField.length() > columnWidths[j]) {
				formattedField = formattedField.substring(0, columnWidths[j] - 1) + "+";
			}
			sb.append("| " + formattedField + " ");
		}
		sb.append("|\n");

		// Borde entre encabezado y cuerpo
		sb.append("├");
		for (int j = 0; j < columns - 1; j++) {
			sb.append(horizontalCellBorders[j]).append("┼");
		}
		sb.append(horizontalCellBorders[columns - 1]).append("┤\n");

		// Filas
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < columns; j++) {
				String fieldFormatted;
				try {
					fieldFormatted = String.format(columnFormats.get(j), fields.get(j).get(objects[i]));
				} catch (IllegalAccessException e) {
					throw new RuntimeException("No se pudo acceder al campo " + fields.get(j).getName(), e);
				}
				if (fieldFormatted.length() > columnWidths[j]) {
					fieldFormatted = fieldFormatted.substring(0, columnWidths[j] - 1) + "+";
				}
				sb.append("| " + fieldFormatted + " ");
			}
			sb.append("|\n");
		}
		// Borde inferior tabla
		sb.append("└");
		for (int j = 0; j < columns - 1; j++) {
			sb.append(horizontalCellBorders[j]).append("┴");
		}
		sb.append(horizontalCellBorders[columns - 1]).append("┘\n");
		
		return sb.toString();
	}
	
	// ------------------------------------------------------------------------
    // FILTRADO DE CAMPOS (INTERNO)
    // ------------------------------------------------------------------------
	
	/**
	 * Obtiene los campos de una clase aplicando un filtro por nombre.
	 * El modo de filtrado puede ser:
	 * - "only": devuelve solo los campos indicados.
	 * - "except": devuelve todos los campos salvo los indicados.
	 */
	private static List<Field> getFilteredFields(Class<? extends Object> clazz, String filterMode, String[] fieldNames) {

		List<ArrayList<Field>> fieldsByClassHierarchy = new ArrayList<>();
		
        while (clazz != null) { // Recorre la jerarquía de clases
        	ArrayList<Field> fieldsInClass = new ArrayList<>();
        	
            for (Field field : clazz.getDeclaredFields()) {
            	field.setAccessible(true);
            	String fieldName = field.getName();
            	
    		    boolean isInList = Arrays.asList(fieldNames).contains(fieldName);
				if ((filterMode == "only" && isInList) || (filterMode == "except" && !isInList)) {
					fieldsInClass.add(field);
				}
			}
            
            fieldsByClassHierarchy.add(fieldsInClass);
            clazz = clazz.getSuperclass();
        }
        
        ArrayList<Field> fields = new ArrayList<>();
        
        // Recorrer el ArrayList de ArrayLists (de las clases más generales a las más específicas)
        for (int i = fieldsByClassHierarchy.size() - 1; i>=0; i--) {
            fields.addAll(fieldsByClassHierarchy.get(i));
        }
        return fields;
	}

	// ------------------------------------------------------------------------
    // MOSTRAR TEXTO MONOESPACIADO EN DIÁLOGOS
    // ------------------------------------------------------------------------
	
	/**
	 * Muestra en un cuadro de diálogo un mensaje usando una fuente monoespaciada.
	 *
	 * @param mensaje Texto que se mostrará en el diálogo.
	 */
	public static void showMonospacedTextInDialog (String mensaje) {
		JTextArea textArea = convertToTextArea(mensaje);
		JOptionPane.showMessageDialog(null, textArea);
	}
	
	/**
	 * Convierte un mensaje de texto en un JTextArea de solo lectura
	 * con fuente monoespaciada.
	 *
	 * @param mensaje Texto a convertir.
	 * @return JTextArea configurado con el contenido del mensaje.
	 */
	private static JTextArea convertToTextArea (String mensaje) {
		JTextArea textArea = new JTextArea(mensaje);
	    textArea.setOpaque( false );
	    textArea.setEditable( false );
	    textArea.setFont(new Font("Consolas", Font.BOLD, FONT_SIZE));
	    return textArea;
	}
}
