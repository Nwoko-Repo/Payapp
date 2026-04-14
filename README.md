# Name: PayApp
_Payment Authorization Service that processes ISO 8583 authorization requests and returns appropriate responses._

### How to Run
- Add j8583 dependency included in the project to local maven repository by ruuning the syntax below
 
- - mvn install:install-file -Dfile=_path to j8583-2.0.0.jar_ -DgroupId=com.solab -DartifactId=j8583 -Dversion=2.0.0 -Dpackaging=jar
- Start springboot project
- - mvn springboot:run

### How to Test
TestClient class was created for testing, to enable form adequate request in ISO8583 format
- Open TestClient and click run on the IDE

### Dependencies
- Netty-4.2.12.Final
- J8583-2.0.0 (com.solab)
- Java-17


