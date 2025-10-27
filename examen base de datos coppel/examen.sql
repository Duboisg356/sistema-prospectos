select * from documento

select * from prospecto

-- 1. Creación de la tabla Alumnos
CREATE TABLE Alumnos (
    ID INT PRIMARY KEY,
    Nombre VARCHAR(100) NOT NULL,
    Apellidos VARCHAR(100),
    Edad INT
);

-- 2. Creación de la tabla Grupo
CREATE TABLE Grupo (
    ID INT PRIMARY KEY,
    Nombre VARCHAR(100),
    Grado INT NOT NULL
);

-- 3. Creación de la tabla Salon (tabla de unión)
CREATE TABLE Salon (
    ID_GRUPO INT,
    ID_ALUMNO INT,
    
    -- Llaves foráneas
    FOREIGN KEY (ID_GRUPO) REFERENCES Grupo(ID),
    FOREIGN KEY (ID_ALUMNO) REFERENCES Alumnos(ID) ON DELETE CASCADE
);








-- Insertar datos en Alumnos
INSERT INTO Alumnos (ID, Nombre, Apellidos, Edad) VALUES
(1, 'Juan', 'Lopez', 18),
(2, 'Maria', 'Sanchez', 19),
(3, 'Antonia', 'Ramirez', 18),
(4, 'Jesus', 'Velarde', 17);

-- Insertar datos en Grupo (basado en la interpretación de los datos)
INSERT INTO Grupo (ID, Nombre, Grado) VALUES
(1, 'Matutino A', 1),
(2, 'Matutino B', 1),
(3, 'Vespertino A', 2),
(4, 'Vespertino B', 2);

-- Insertar datos en Salon (las relaciones)
INSERT INTO Salon (ID_GRUPO, ID_ALUMNO) VALUES
(1, 4),
(2, 3),
(3, 2),
(4, 1);



--De la Tabla Alumnos, mostrar solamente los campos Nombre y Apellidos.
SELECT Nombre, Apellidos
FROM Alumnos;




--De la Tabla Alumnos, mostrar solamente los campos Nombre y Apellidos, de todos aquellos alumnos mayores a 18 y que su apellido contenga al final la letras "ez".
SELECT Nombre, Apellidos
FROM Alumnos
WHERE Edad > 18 
  AND Apellidos LIKE '%ez';




--Mostrar el nombre del Grupo al que pertenece cada Alumno.
SELECT 
    A.Nombre AS Nombre_Alumno,
    A.Apellidos AS Apellidos_Alumno,
    G.Nombre AS Nombre_Grupo
FROM 
    Alumnos AS A
JOIN 
    Salon AS S ON A.ID = S.ID_ALUMNO
JOIN 
    Grupo AS G ON S.ID_GRUPO = G.ID;


--Actualizar el ID_Grupo a 4 aquellos Alumnos cuya edad sea menor a 18.
UPDATE Salon
SET ID_GRUPO = 4
WHERE ID_ALUMNO IN (
    SELECT ID
    FROM Alumnos
    WHERE Edad < 18
);




--Borrar todos aquellos Alumnos que estén en Grado 2.
DELETE FROM Alumnos
WHERE ID IN (
    SELECT S.ID_ALUMNO
    FROM Salon AS S
    JOIN Grupo AS G ON S.ID_GRUPO = G.ID
    WHERE G.Grado = 2
);




--Mostrar el total de Alumnos por Grado.
SELECT 
    G.Grado,
    COUNT(S.ID_ALUMNO) AS Total_Alumnos
FROM 
    Grupo AS G
JOIN 
    Salon AS S ON G.ID = S.ID_GRUPO
GROUP BY 
    G.Grado
ORDER BY
    G.Grado;