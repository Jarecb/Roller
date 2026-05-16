# roll

A small jMonkeyEngine project.

Prerequisites
- Java JDK 25 (or newer)
- Apache Maven 3.6+

Build
- Open a terminal in the project root and run:

  mvn -DskipTests clean package

This compiles the project and writes classes to target/ and a JAR to target/roll-1.0-SNAPSHOT.jar.

Run
Option A — from an IDE (recommended)
1. Import the project as a Maven project.
2. Create a launcher class with a main method and run it. Example launcher:

```java
package com.jarec.launcher;

public class Launcher {
    public static void main(String[] args) {
        com.jarec.roller.game.Roller app = new com.jarec.roller.game.Roller();
        app.start();
    }
}
```

Option B — from the command line
1. Ensure dependencies are on the classpath and run the main class directly. Example using the copied-dependencies approach:

  mvn dependency:copy-dependencies -DoutputDirectory=target/dependency
  java -cp "target/classes;target/dependency/*" com.jarec.roller.game.Roller

Notes
- The project uses jMonkeyEngine (see pom.xml). Running requires a desktop OpenGL environment.
- If you want a single executable JAR, add a shading plugin and specify the main class in the build configuration.
