# Practica 7A - PSP2.1
Requisitos: JDK 11 o superior y Maven 3 disponible en PATH del agente Jenkins.
Prueba local: `mvn clean test` y `java -cp target/classes Main`.
En Jenkins crear un Pipeline, seleccionar Pipeline script from SCM, Git, URL del repositorio y rama correspondiente. Script Path: Jenkinsfile. Ejecutar Build Now.
Deliver archiva resultado.txt. Las pruebas JUnit verifican los nueve valores de cada caso de referencia del PDF.
Los tests 3 y 4 requieren datos reales de las practicas 3A-6A. Completar historico.csv y ejecutar `java -cp target/classes Main historico.csv 200` (reemplazar 200 por proxy real de 7A). Para automatizarlos cambiar el comando de Deliver con esos argumentos fijos. No se inventan los datos.
