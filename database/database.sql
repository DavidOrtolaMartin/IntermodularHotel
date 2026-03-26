CREATE DATABASE IF NOT EXISTS java_peliculas;
USE java_peliculas;

CREATE TABLE peliculas (
    id INT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(255) NOT NULL,
    anyo INT NOT NULL,
    PRIMARY KEY (id)
);

INSERT INTO peliculas (titulo, anyo) VALUES
('El Padrino', 1972),
('El Padrino II', 1974),
('El Caballero Oscuro', 2008),
('Pulp Fiction', 1994),
('Forrest Gump', 1994),
('Matrix', 1999),
('Gladiator', 2000),
('Titanic', 1997),
('Interestelar', 2014),
('Parásitos', 2019),
('La Lista de Schindler', 1993),
('El Señor de los Anillos: La Comunidad del Anillo', 2001),
('El Señor de los Anillos: Las Dos Torres', 2002),
('El Señor de los Anillos: El Retorno del Rey', 2003),
('Inception', 2010),
('Whiplash', 2014),
('El Club de la Lucha', 1999),
('Seven', 1995),
('La Vida es Bella', 1997),
('Joker', 2019);