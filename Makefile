.PHONY: test package run docker

test:
	mvn -q test

package:
	mvn -q -DskipTests package

run: package
	PORT=8080 java -jar target/warehouse-java-api-0.1.0.jar

docker: package
	docker build -t warehouse-java-api:local .