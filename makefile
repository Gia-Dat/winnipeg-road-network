build: src/Main.java
	javac -d out -sourcepath src src/Main.java

run: build
	java -cp out;mssql-jdbc-11.2.0.jre11.jar Main

clean: build
	rm -rf out