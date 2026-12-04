
begin;


-- se limpian todas las tablas para poder correr el script varias veces sin que choquen los ids
truncate table valoracion_ruta, meta, inscripcion, sesionXdispositivo, sesion,
	dispositivo, evento, ruta, tipo_actividad, usuario
	restart identity cascade;


-- usuarios
-- la fecha de registro siempre es antes de las sesiones de cada uno
-- los 3 usuarios de prueba tienen la contrasena "clave123" (aqui va el hash BCrypt, no la contrasena)
insert into usuario (ID_usuario, nombre_completo, correo, fecha_registro, fecha_nacimiento, contrasena_hash) values
	(1, 'María José Vargas Solano', 'mariajose.vargas@correo.com', '2025-01-15', '1998-04-22', '$2a$10$yd.3GTFYcByCM0xkvRfhWeBeHNqqugQVY8DQ18HWcJVOSMBPPJqyu'),
	(2, 'Daniel Quesada Mora', 'daniel.quesada@correo.com', '2025-03-02', '1993-11-08', '$2a$10$yd.3GTFYcByCM0xkvRfhWeBeHNqqugQVY8DQ18HWcJVOSMBPPJqyu'),
	(3, 'Sofía Jiménez Rojas', 'sofia.jimenez@correo.com', '2025-06-20', '2001-07-30', '$2a$10$yd.3GTFYcByCM0xkvRfhWeBeHNqqugQVY8DQ18HWcJVOSMBPPJqyu');


-- tipos de actividad
-- ID_tipo no es serial, por eso aqui si o si se pone el id a mano
insert into tipo_actividad (ID_tipo, nombre_tipo_actividad, descripcion) values
	(1, 'running', 'Carrera a pie en calle, parque o pista'),
	(2, 'ciclismo de ruta', 'Bicicleta en carretera'),
	(3, 'trail running', 'Carrera en montaña o senderos de tierra'),
	(4, 'ciclismo indoor', 'Bicicleta en rodillo o clase de spinning'),
	(5, 'running en caminadora', 'Correr en caminadora, en la casa o el gimnasio');


-- rutas
-- son de todos los usuarios (no tienen dueño), la de la sabana es la que mas se repite
-- desnivel en metros, distancia en km
insert into ruta (ID_ruta, nombre_ruta, ubicacion, desnivel, tipo_superficie, distancia_km) values
	(1, 'Vuelta a La Sabana', 'Parque Metropolitano La Sabana, San José', 15, 'asfalto', 5),
	(2, 'Lankester - Paraíso', 'Paraíso, Cartago', 180, 'asfalto', 12),
	(3, 'Subida al Irazú', 'Cartago centro - cráter del Volcán Irazú', 1950, 'asfalto', 31),
	(4, 'Sendero Prusia', 'Sector Prusia, Parque Nacional Volcán Irazú', 450, 'tierra', 8),
	(5, 'Pista atlética del Estadio Nacional', 'La Sabana, San José', 0, 'pista', 5),
	(6, 'Paraíso - Ujarrás', 'Paraíso - Ujarrás, Cartago', 400, 'asfalto', 24),
	(7, 'Playa de Jacó', 'Jacó, Puntarenas', 0, 'arena', 6);


-- eventos
-- el maraton de san jose (5) todavia no ha pasado, por eso sus inscripciones no tienen tiempo ni posicion
insert into evento (ID_evento, ID_tipo, nombre_evento, fecha, hora_inicio, hora_cierre, ubicacion) values
	(1, 1, 'Medio Maratón de Cartago', '2025-10-12', '06:00', '10:00', 'Cartago centro'),   -- running
	(2, 1, 'Carrera 10K La Sabana', '2026-03-15', '06:00', '09:00', 'Parque La Sabana, San José'),   -- running
	(3, 2, 'Vuelta Recreativa al Irazú', '2026-05-10', '05:30', '13:00', 'Cartago - Volcán Irazú'),   -- ciclismo de ruta
	(4, 3, 'Trail Prusia 15K', '2026-07-19', '06:30', '11:30', 'Sector Prusia, Volcán Irazú'),   -- trail running
	(5, 1, 'Maratón de San José', '2026-11-29', '05:00', '11:00', 'San José centro');   -- running


-- dispositivos
-- cada dispositivo es de un solo usuario (relacion posee)
insert into dispositivo (ID_dispositivo, ID_usuario, tipo, marca, modelo, anio) values
	(1, 1, 'reloj', 'Garmin', 'Forerunner 255', 2023),   -- usuario 1
	(2, 1, 'banda cardiaca', 'Polar', 'H10', 2022),   -- usuario 1
	(3, 1, 'celular', 'Samsung', 'Galaxy S23', 2023),   -- usuario 1
	(4, 2, 'ciclocomputador', 'Garmin', 'Edge 530', 2022),   -- usuario 2
	(5, 2, 'banda cardiaca', 'Wahoo', 'TICKR', 2021),   -- usuario 2
	(6, 2, 'rodillo', 'Wahoo', 'KICKR Core', 2023),   -- usuario 2
	(7, 2, 'reloj', 'Coros', 'Pace 3', 2024),   -- usuario 2
	(8, 3, 'reloj', 'Apple', 'Watch SE', 2024),   -- usuario 3
	(9, 3, 'caminadora', 'NordicTrack', 'T 6.5 S', 2022),   -- usuario 3
	(10, 3, 'celular', 'Xiaomi', 'Redmi Note 13', 2024);   -- usuario 3


-- sesiones
-- ahora tienen distancia, bpm y calorias, en vez de guardarlo en la tabla de metrica (que ya no existe)
-- si es_interior = true la ruta va en null (caminadora, rodillo, spinning)
-- si es exterior siempre lleva ruta

-- usuario 1 (maria jose, corredora)
insert into sesion (ID_sesion, ID_usuario, ID_tipo, ID_ruta, ID_evento, fecha, hora_inicio, hora_finalizacion, es_interior, distancia_km, bpm_promedio, calorias) values
	(1, 1, 1, 1, null, '2025-02-09', '05:45:00', '06:15:29', false, 5, 158, 307),   -- running, Vuelta a La Sabana
	(2, 1, 1, 1, null, '2025-03-16', '05:45:00', '06:43:36', false, 10, 161, 628),   -- running, Vuelta a La Sabana
	(3, 1, 1, 2, null, '2025-04-27', '06:00:00', '07:11:42', false, 12, 146, 750),   -- running, Lankester - Paraiso
	(4, 1, 5, null, null, '2025-06-08', '18:00:00', '18:35:30', true, 5.79, 145, 356),   -- running en caminadora
	(5, 1, 3, 4, null, '2025-07-20', '05:45:00', '06:52:41', false, 8, 162, 527),   -- trail running, Sendero Prusia
	(6, 1, 1, 1, null, '2025-08-31', '06:00:00', '06:57:45', false, 10, 149, 612),   -- running, Vuelta a La Sabana
	(7, 1, 1, 2, null, '2025-09-21', '06:15:00', '07:23:39', false, 12, 156, 723),   -- running, Lankester - Paraíso
	(8, 1, 1, 5, null, '2025-11-16', '05:30:00', '06:02:46', false, 6, 152, 377),   -- running, Pista atletica del Estadio Nacional
	(9, 1, 5, null, null, '2026-01-18', '18:15:00', '19:00:14', true, 8.09, 152, 502),   -- running en caminadora
	(10, 1, 1, 1, null, '2026-02-15', '06:00:00', '06:52:59', false, 10, 150, 601),   -- running, Vuelta a La Sabana
	(11, 1, 1, 1, 2, '2026-03-15', '06:00:00', '06:49:10', false, 10, 168, 620),   -- dia de la Carrera 10K La Sabana (evento 2)
	(12, 1, 3, 4, null, '2026-05-24', '06:15:00', '07:15:35', false, 8, 157, 483),   -- trail running, Sendero Prusia
	(13, 1, 1, 5, null, '2026-08-09', '06:30:00', '07:01:04', false, 6, 161, 372),   -- running, Pista atletica del Estadio Nacional
	(14, 1, 1, 2, null, '2026-09-06', '06:30:00', '07:31:55', false, 12, 160, 731),   -- running, Lankester - Paraiso
	(15, 1, 1, 1, null, '2026-09-13', '05:45:00', '06:35:09', false, 10, 150, 602),   -- running, Vuelta a La Sabana
	(16, 1, 1, 2, null, '2026-09-20', '06:15:00', '07:13:49', false, 12, 152, 745),   -- running, Lankester - Paraiso
	(17, 1, 1, 1, null, '2026-09-27', '05:45:00', '07:01:43', false, 15, 162, 982),   -- running, Vuelta a La Sabana
	(18, 1, 1, 1, null, '2026-10-04', '06:15:00', '07:04:16', false, 10, 161, 626);   -- running, Vuelta a La Sabana

-- usuario 2 (daniel, ciclista)
insert into sesion (ID_sesion, ID_usuario, ID_tipo, ID_ruta, ID_evento, fecha, hora_inicio, hora_finalizacion, es_interior, distancia_km, bpm_promedio, calorias) values
	(19, 2, 2, 6, null, '2025-03-09', '05:45:00', '07:38:20', false, 48, 137, 1171),   -- ciclismo de ruta, Paraiso - Ujarras
	(20, 2, 4, null, null, '2025-04-13', '17:30:00', '18:30:00', true, 28.66, 142, 619),   -- ciclismo indoor
	(21, 2, 2, 3, null, '2025-05-18', '06:15:00', '08:50:36', false, 31, 160, 1971),   -- ciclismo de ruta, Subida al Irazú
	(22, 2, 2, 6, null, '2025-07-06', '06:30:00', '08:28:59', false, 48, 140, 1229),   -- ciclismo de ruta, Paraiso - Ujarras
	(23, 2, 4, null, null, '2025-09-14', '18:15:00', '19:05:00', true, 22.51, 147, 522),   -- ciclismo indoor
	(24, 2, 2, 6, null, '2025-11-02', '05:30:00', '06:27:36', false, 24, 142, 595),   -- ciclismo de ruta, Paraiso - Ujarras
	(25, 2, 4, null, null, '2026-01-11', '18:30:00', '19:20:00', true, 25.69, 141, 463),   -- ciclismo indoor
	(26, 2, 2, 3, 3, '2026-05-10', '05:30:00', '08:18:15', false, 31, 158, 2187),   -- dia de la Vuelta Recreativa al Irazu (evento 3)
	(27, 2, 4, null, null, '2026-07-07', '18:00:00', '19:00:00', true, 27.55, 137, 555),   -- ciclismo indoor
	(28, 2, 4, null, null, '2026-07-21', '18:15:00', '19:15:00', true, 28.84, 143, 601),   -- ciclismo indoor
	(29, 2, 4, null, null, '2026-08-04', '17:30:00', '18:15:00', true, 22.55, 145, 434),   -- ciclismo indoor
	(30, 2, 2, 6, null, '2026-08-23', '05:30:00', '06:28:06', false, 24, 141, 600),   -- ciclismo de ruta, Paraiso - Ujarras
	(31, 2, 4, null, null, '2026-09-15', '18:15:00', '19:30:00', true, 35.76, 143, 694),   -- ciclismo indoor
	(32, 2, 2, 3, null, '2026-10-04', '06:00:00', '08:36:32', false, 31, 155, 1982),   -- ciclismo de ruta, Subida al Irazu
	(33, 2, 4, null, null, '2026-10-08', '18:15:00', '19:00:00', true, 20.51, 140, 465);   -- ciclismo indoor

-- usuario 3 (sofia, mixto: corre y hace spinning)
insert into sesion (ID_sesion, ID_usuario, ID_tipo, ID_ruta, ID_evento, fecha, hora_inicio, hora_finalizacion, es_interior, distancia_km, bpm_promedio, calorias) values
	(34, 3, 5, null, null, '2025-07-05', '18:30:00', '19:01:53', true, 4.89, 148, 278),   -- running en caminadora
	(35, 3, 1, 1, null, '2025-08-16', '05:45:00', '06:16:01', false, 5, 164, 299),   -- running, Vuelta a La Sabana
	(36, 3, 4, null, null, '2025-10-25', '17:30:00', '18:20:00', true, 21.64, 142, 415),   -- ciclismo indoor
	(37, 3, 1, 7, null, '2025-12-28', '06:00:00', '06:44:42', false, 6, null, 416),   -- running, Playa de Jaco
	(38, 3, 5, null, null, '2026-02-07', '18:00:00', '18:43:12', true, 6.9, 151, 383),   -- running en caminadora
	(39, 3, 1, 1, 2, '2026-03-15', '06:00:00', '06:58:42', false, 10, 171, 580),   -- dia de la Carrera 10K La Sabana (evento 2)
	(40, 3, 1, 7, null, '2026-04-18', '06:30:00', '07:14:52', false, 6, null, 413),   -- running, Playa de Jaco
	(41, 3, 5, null, null, '2026-08-02', '17:30:00', '18:18:07', true, 8.05, 151, 464),   -- running en caminadora
	(42, 3, 1, 1, null, '2026-08-12', '06:15:00', '07:13:12', false, 10, 164, 578),   -- running, Vuelta a La Sabana
	(43, 3, 4, null, null, '2026-08-19', '18:00:00', '18:45:00', true, 19.39, 140, 371),   -- ciclismo indoor
	(44, 3, 5, null, null, '2026-08-26', '18:00:00', '18:34:47', true, 6.0, 151, 334),   -- running en caminadora
	(45, 3, 1, 1, null, '2026-09-19', '05:45:00', '06:13:19', false, 5, 151, 298);   -- running, Vuelta a La Sabana


-- dispositivos usados en cada sesion (relacion usa, N a M)
-- ojo: cada sesion solo usa dispositivos del mismo usuario que la hizo

-- usuario 1 (maria jose, corredora)
insert into sesionXdispositivo (ID_sesion, ID_dispositivo) values
	(1, 1),
	(2, 1),
	(2, 2),
	(3, 1),
	(3, 2),
	(4, 1),
	(5, 1),
	(5, 2),
	(6, 1),
	(6, 2),
	(7, 1),
	(7, 2),
	(8, 1),
	(8, 2),
	(9, 1),
	(10, 1),
	(10, 2),
	(11, 1),
	(11, 2),
	(12, 1),
	(12, 2),
	(13, 1),
	(13, 2),
	(14, 1),
	(14, 2),
	(15, 1),
	(16, 1),
	(16, 2),
	(17, 1),
	(17, 2),
	(18, 1);

-- usuario 2 (daniel, ciclista)
insert into sesionXdispositivo (ID_sesion, ID_dispositivo) values
	(19, 4),
	(19, 5),
	(20, 6),
	(20, 5),
	(21, 4),
	(21, 5),
	(22, 4),
	(22, 5),
	(23, 6),
	(23, 5),
	(24, 4),
	(24, 5),
	(25, 6),
	(25, 5),
	(26, 4),
	(26, 5),
	(27, 6),
	(27, 5),
	(27, 7),
	(28, 6),
	(28, 5),
	(29, 6),
	(29, 5),
	(29, 7),
	(30, 4),
	(30, 5),
	(31, 6),
	(31, 5),
	(31, 7),
	(32, 4),
	(32, 5),
	(33, 6),
	(33, 5);

-- usuario 3 (sofia, mixto: corre y hace spinning)
insert into sesionXdispositivo (ID_sesion, ID_dispositivo) values
	(34, 9),
	(34, 8),
	(35, 8),
	(36, 8),
	(37, 10),
	(38, 9),
	(38, 8),
	(39, 8),
	(40, 10),
	(41, 9),
	(41, 8),
	(42, 8),
	(43, 8),
	(44, 9),
	(44, 8),
	(45, 8);


-- inscripciones a eventos (relacion inscribe, N a M)
-- los tiempos de los 10K y de la vuelta al irazu coinciden con las sesiones de ese dia
insert into inscripcion (ID_usuario, ID_evento, dorsal, tiempo, posicion) values
	(1, 1, 1045, '01:52:30', 214),
	(1, 2, 312, '00:49:10', 87),
	(1, 4, 58, '02:05:44', 31),
	(1, 5, 2210, null, null),
	(2, 3, 77, '02:48:15', 19),
	(3, 2, 455, '00:58:42', 203),
	(3, 5, 2388, null, null);


-- metas
-- las que tienen evento apuntan a una carrera, las que no son metas propias de entrenamiento
-- el estado de las metas que ya terminaron va de acuerdo con las sesiones que se metieron arriba
insert into meta (ID_meta, ID_usuario, ID_evento, descripcion, valor_objetivo, unidad, fecha_inicio, fecha_finalizacion, estado) values
	(1, 1, 1, 'Terminar el Medio Maratón de Cartago en menos de 2 horas', 21.1, 'km', '2025-07-01', '2025-10-12', 'cumplida'),
	(2, 1, 5, 'Preparar el Maratón de San José', 42.2, 'km', '2026-07-01', '2026-11-29', 'en_progreso'),
	(3, 1, null, 'Correr 45 km en septiembre', 45, 'km', '2026-09-01', '2026-09-30', 'cumplida'),
	(4, 2, 3, 'Subir completo al Irazú en la Vuelta Recreativa', 31, 'km', '2026-02-01', '2026-05-10', 'cumplida'),
	(5, 2, null, 'Hacer 6 sesiones de rodillo en el trimestre', 6, 'sesiones', '2026-07-01', '2026-09-30', 'abandonada'),
	(6, 2, null, 'Acumular 8 horas de bici en octubre', 8, 'horas', '2026-10-01', '2026-10-31', 'en_progreso'),
	(7, 3, 2, 'Terminar mi primer 10K', 10, 'km', '2026-01-05', '2026-03-15', 'cumplida'),
	(8, 3, null, 'Entrenar 300 minutos en agosto', 300, 'minutos', '2026-08-01', '2026-08-31', 'abandonada'),
	(9, 3, 5, 'Correr mi primer maratón', 42.2, 'km', '2026-11-01', '2026-11-29', 'pendiente');


-- valoraciones de rutas (relacion valora, N a M)
-- cada usuario solo califica rutas que si ha recorrido, con la fecha de la ultima vez que fue
insert into valoracion_ruta (ID_usuario, ID_ruta, calificacion, comentario, fecha) values
	(1, 1, 5, 'Plana, con sombra y siempre hay gente corriendo', '2026-10-04'),
	(1, 2, 4, 'Muy bonita pero en la mañana pasan muchos carros', '2026-09-20'),
	(1, 4, 5, 'El mejor trail cerca de Cartago, ojo con el barro en invierno', '2026-05-24'),
	(1, 5, 3, 'Sirve para series pero dar vueltas aburre', '2026-08-09'),
	(2, 3, 5, 'Durísima, pero la vista desde el cráter vale la pena', '2026-10-04'),
	(2, 6, 4, 'Buen fondo, la bajada a Ujarrás es espectacular', '2026-08-23'),
	(3, 1, 4, 'Perfecta para empezar a correr', '2026-09-19'),
	(3, 7, 3, 'Correr en arena cansa el doble', '2026-04-18');


-- se acomodan los serial para que el siguiente id que se genere sea el que sigue despues del ultimo
-- (sin esto, un insert nuevo sin id intentaria usar el 1 y chocaria con la llave primaria)
select setval(pg_get_serial_sequence('usuario', 'id_usuario'), (select max(ID_usuario) from usuario));
select setval(pg_get_serial_sequence('ruta', 'id_ruta'), (select max(ID_ruta) from ruta));
select setval(pg_get_serial_sequence('evento', 'id_evento'), (select max(ID_evento) from evento));
select setval(pg_get_serial_sequence('dispositivo', 'id_dispositivo'), (select max(ID_dispositivo) from dispositivo));
select setval(pg_get_serial_sequence('sesion', 'id_sesion'), (select max(ID_sesion) from sesion));
select setval(pg_get_serial_sequence('meta', 'id_meta'), (select max(ID_meta) from meta));


commit;


select count(*) from sesion;

