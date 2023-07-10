# Base Form Drools Engine

Project for executing drools rules from endpoint or kakfa streams. Each form listened will be executed and the result
stored on a database for future use.

## Compilation

As including AspectJ, Kafka and Drools, is very possible to have heap issues when compiling. Please ensure you have this
option for maven:

 ```
export MAVEN_OPTS="-Xmx1024m"
```
