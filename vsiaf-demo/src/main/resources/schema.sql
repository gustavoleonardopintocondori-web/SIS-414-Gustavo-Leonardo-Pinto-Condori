CREATE TABLE demo_records (
 recurso VARCHAR(60) NOT NULL, id BIGINT NOT NULL, contenido CLOB NOT NULL,
 PRIMARY KEY(recurso,id)
);
CREATE TABLE unidadadmin (
 ENTIDAD VARCHAR(4) NOT NULL, UNIDAD VARCHAR(5) NOT NULL,
 DESCRIP VARCHAR(120), CIUDAD VARCHAR(20), ESTADOUNI NUMERIC(1,0) NOT NULL CHECK(ESTADOUNI BETWEEN 0 AND 9),
 PRIMARY KEY(ENTIDAD,UNIDAD)
);
INSERT INTO unidadadmin VALUES ('DEMO','ADM','Administracion de prueba','Potosi',1);
INSERT INTO unidadadmin VALUES ('0','pos','admin','Tomas Frias',1);
INSERT INTO unidadadmin VALUES ('0','UEEA','escuela de la ciudad de Potosi donde hay 500 estudiantes','Potosi',1);
INSERT INTO unidadadmin VALUES ('0','UETF','ubvicada en la ciudad de Potosi','Potosi',1);
INSERT INTO unidadadmin VALUES ('0','BIBLI','POTOSi','BIBLIOTECA CENTRAL',1);

-- Catálogo parcial transcrito de capturas. Códigos DEMO no oficiales; vidas y banderas sólo si visibles.
INSERT INTO demo_records VALUES ('grupos-contables',1,'{"codigo":"DEMO-G01","descripcion":"EDIFICACIONES","observ":"Catálogo de práctica; código interno no oficial.","vidaUtil":40,"depreciar":true,"actualizar":true}');
INSERT INTO demo_records VALUES ('grupos-contables',2,'{"codigo":"DEMO-G02","descripcion":"MUEBLES Y ENSERES DE OFICINA","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',3,'{"codigo":"DEMO-G03","descripcion":"MAQUINARIA EN GENERAL","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',4,'{"codigo":"DEMO-G04","descripcion":"EQUIPO MÉDICO Y DE LABORATORIO","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',5,'{"codigo":"DEMO-G05","descripcion":"EQUIPO DE COMUNICACIONES","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',6,'{"codigo":"DEMO-G06","descripcion":"EQUIPO EDUCACIONAL Y RECREATIVO","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',7,'{"codigo":"DEMO-G07","descripcion":"BARCOS Y LANCHAS EN GENERAL","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',8,'{"codigo":"DEMO-G08","descripcion":"VEHÍCULOS AUTOMOTORES","observ":"Catálogo de práctica; código interno no oficial.","vidaUtil":5,"depreciar":true}');
INSERT INTO demo_records VALUES ('grupos-contables',9,'{"codigo":"DEMO-G09","descripcion":"AVIONES","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',10,'{"codigo":"DEMO-G10","descripcion":"MAQUINARIA PARA LA CONSTRUCCIÓN","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',11,'{"codigo":"DEMO-G11","descripcion":"MAQUINARIA AGRÍCOLA","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',12,'{"codigo":"DEMO-G12","descripcion":"ANIMALES DE TRABAJO","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',13,'{"codigo":"DEMO-G13","descripcion":"HERRAMIENTAS EN GENERAL","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',14,'{"codigo":"DEMO-G14","descripcion":"REPRODUCTORES Y HEMBRAS DE PEDIGREE","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',15,'{"codigo":"DEMO-G15","descripcion":"EQUIPOS DE COMPUTACIÓN","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',16,'{"codigo":"DEMO-G16","descripcion":"CANALES DE REGADÍO Y POZOS","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',17,'{"codigo":"DEMO-G17","descripcion":"ESTANQUES, BAÑADEROS Y ABREVADEROS","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',18,'{"codigo":"DEMO-G18","descripcion":"ALAMBRADOS, TRANQUERAS Y VALLAS","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',19,'{"codigo":"DEMO-G19","descripcion":"VIVIENDAS PARA EL PERSONAL","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',20,'{"codigo":"DEMO-G20","descripcion":"MUEBLES Y ENSERES EN VIVIENDAS DE PERSONAL","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',21,'{"codigo":"DEMO-G21","descripcion":"SILOS, ALMACENES Y GALPONES","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',22,'{"codigo":"DEMO-G22","descripcion":"TINGLADOS Y COBERTIZOS DE MADERA","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',23,'{"codigo":"DEMO-G23","descripcion":"TINGLADOS Y COBERTIZOS DE METAL","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',24,'{"codigo":"DEMO-G24","descripcion":"INSTALACIÓN DE ELECTRIFICACIÓN Y TELEFONÍA RURAL","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',25,'{"codigo":"DEMO-G25","descripcion":"CAMINOS INTERIORES","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',26,'{"codigo":"DEMO-G26","descripcion":"CAÑA DE AZÚCAR","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',27,'{"codigo":"DEMO-G27","descripcion":"VIDES","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',28,'{"codigo":"DEMO-G28","descripcion":"FRUTALES","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',29,'{"codigo":"DEMO-G29","descripcion":"LÍNEAS DE RECOLECCIÓN DE LA INDUSTRIA PETROLERA","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',30,'{"codigo":"DEMO-G30","descripcion":"POZOS PETROLEROS","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',31,'{"codigo":"DEMO-G31","descripcion":"EQUIPOS DE CAMPO DE LA INDUSTRIA PETROLERA","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',32,'{"codigo":"DEMO-G32","descripcion":"PLANTA DE PROCESAMIENTO DE LA INDUSTRIA PETROLERA","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',33,'{"codigo":"DEMO-G33","descripcion":"DUCTOS DE LA INDUSTRIA PETROLERA","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',34,'{"codigo":"DEMO-G34","descripcion":"TERRENOS","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',35,'{"codigo":"DEMO-G35","descripcion":"OTROS ACTIVOS FIJOS","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',36,'{"codigo":"DEMO-G36","descripcion":"ACTIVOS INTANGIBLES","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',37,'{"codigo":"DEMO-G37","descripcion":"EQUIPO E INSTALACIONES","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',38,'{"codigo":"DEMO-G38","descripcion":"OTRAS PLANTACIONES","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('grupos-contables',39,'{"codigo":"DEMO-G39","descripcion":"ACTIVOS MUSEOLÓGICOS Y CULTURALES","observ":"Catálogo de práctica; código interno no oficial."}');
INSERT INTO demo_records VALUES ('auxiliares',1,'{"codigo":"DEMO-A01","descripcion":"OFICINA","grupoId":1}');
INSERT INTO demo_records VALUES ('auxiliares',2,'{"codigo":"DEMO-A02","descripcion":"BAÑO","grupoId":1}');
INSERT INTO demo_records VALUES ('auxiliares',3,'{"codigo":"DEMO-A03","descripcion":"LABORATORIOS","grupoId":1}');
INSERT INTO demo_records VALUES ('auxiliares',4,'{"codigo":"DEMO-A04","descripcion":"DEPÓSITOS","grupoId":1}');
INSERT INTO demo_records VALUES ('auxiliares',5,'{"codigo":"DEMO-A05","descripcion":"ESCRITORIO","grupoId":1}');
INSERT INTO demo_records VALUES ('auxiliares',6,'{"codigo":"DEMO-A06","descripcion":"SILLA","grupoId":1}');
INSERT INTO demo_records VALUES ('auxiliares',7,'{"codigo":"DEMO-A07","descripcion":"COMPUTADORAS","grupoId":1}');
INSERT INTO demo_records VALUES ('auxiliares',8,'{"codigo":"DEMO-A08","descripcion":"AUTOMÓVILES","grupoId":8}');
INSERT INTO demo_records VALUES ('auxiliares',9,'{"codigo":"DEMO-A09","descripcion":"CAMIONETAS","grupoId":8}');
INSERT INTO demo_records VALUES ('auxiliares',10,'{"codigo":"DEMO-A10","descripcion":"MOTOCICLETAS","grupoId":8}');
INSERT INTO demo_records VALUES ('auxiliares',11,'{"codigo":"DEMO-A11","descripcion":"BUSES","grupoId":8}');
INSERT INTO demo_records VALUES ('auxiliares',12,'{"codigo":"DEMO-A12","descripcion":"CAMIÓN","grupoId":8}');
INSERT INTO demo_records VALUES ('auxiliares',13,'{"codigo":"DEMO-A13","descripcion":"MICROBÚS","grupoId":8}');
INSERT INTO demo_records VALUES ('auxiliares',14,'{"codigo":"DEMO-A14","descripcion":"AMBULANCIA","grupoId":8}');
INSERT INTO demo_records VALUES ('auxiliares',15,'{"codigo":"DEMO-A15","descripcion":"TRACTOR","grupoId":8}');
INSERT INTO demo_records VALUES ('auxiliares',16,'{"codigo":"DEMO-A16","descripcion":"CUADRATRACK","grupoId":8}');
INSERT INTO demo_records VALUES ('auxiliares',17,'{"codigo":"DEMO-A17","descripcion":"REMOLQUE","grupoId":8}');
-- Datos ficticios para probar listas sin sustituir padrones reales.
INSERT INTO demo_records VALUES ('oficinas',1,'{"codigo":"DEMO-O1","nombre":"OFICINA DE DEMOSTRACIÓN","unidadId":"UEEA","estado":"ACTIVO"}');
INSERT INTO demo_records VALUES ('responsables',1,'{"codigo":"DEMO-R1","nombre":"RESPONSABLE DE DEMOSTRACIÓN","cargo":"ENCARGADO DE PRUEBA","oficinaId":1,"estado":"ACTIVO"}');
INSERT INTO demo_records VALUES ('estados',1,'{"codigo":"DEMO-E1","descripcion":"BUENO (DEMO)"}');
INSERT INTO demo_records VALUES ('estados',2,'{"codigo":"DEMO-E2","descripcion":"REGULAR (DEMO)"}');
INSERT INTO demo_records VALUES ('estados',3,'{"codigo":"DEMO-E3","descripcion":"MALO (DEMO)"}');
INSERT INTO demo_records VALUES ('organismos-financiadores',1,'{"codigo":"DEMO-F1","nombre":"FINANCIADOR DE DEMOSTRACIÓN"}');
