ifeq ($(OS),Windows_NT)
    CP_SEP := ;
else
    CP_SEP := :
endif

build:
	javac -d out -sourcepath src src/Main.java database_population/Populate.java

run: build
	java -cp "out$(CP_SEP)mssql-jdbc-11.2.0.jre11.jar" Main

clean:
	rm -rf out