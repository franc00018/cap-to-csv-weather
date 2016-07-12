This is a simple tool to convert CAP alerts from Environment Canada to a denormalised CSV file. 
Separator is tabulation (\t) and geometries are in WKT format

use:
java -jar captocsv.jar input.xml output.csv

build:
sbt assembly

This project was created with IntelliJ IDEA Community Edition