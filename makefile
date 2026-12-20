MVN ?= mvn

build:
	@$(MVN) -q clean package -DskipTests

run: build
	@java -jar target/noter-1.0.0.jar
