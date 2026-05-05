.PHONY: build test run-robot run-controller run-api broker clean

broker:
	docker run -d --name activemq -p 61616:61616 -p 8161:8161 apache/activemq-classic:5.18.3

build:
	mvn clean install -DskipTests

test:
	mvn test

run-robot:
	mvn -pl cleanator-robot exec:java -Dexec.mainClass="com.cleanator.robot.RobotLauncher"

run-controller:
	mvn -pl cleanator-controller exec:java -Dexec.mainClass="com.cleanator.controller.ControllerLauncher"

run-api:
	mvn -pl cleanator-api spring-boot:run

clean:
	mvn clean