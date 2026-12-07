# Community Waste and Recycling Manager

A Java desktop application for booking recycling pickups and viewing collection records in Subang Jaya.

## Run Instructions

Start with the source code from GitHub. During the build, Maven creates the `target` folder and writes the executable JAR to `target/community-recycling-1.0.0.jar`.

### 1. Check the tools on your computer

Open PowerShell on Windows or Terminal on macOS or Linux. You will need the following tools.

| Tool | What you need it for | Check the installation |
| --- | --- | --- |
| Git | Download the repository. [Git downloads](https://git-scm.com/downloads) | `git --version` |
| Java Development Kit (JDK) 17 or newer | Compile and run the desktop app. JDK 21 works for both. [Download JDK 21](https://adoptium.net/temurin/releases/?version=21) | `javac -version` and `java -version` |
| Apache Maven | Build the executable JAR from the terminal. The build was tested with Maven 3.9.9. [Maven installation guide](https://maven.apache.org/install.html) | `mvn -version` |

After installing a tool, open a new terminal and run its check. The Java version printed by `mvn -version` should also be **17 or newer**. If you use IntelliJ IDEA, you can use its bundled Maven by following the [IntelliJ build instructions](#build-with-intellij-idea).

### 2. Clone the repository

In the folder where you want to keep the project, run these commands.

```sh
git clone https://github.com/PrestonGit18/Waste-and-recycling-SC.git
cd Waste-and-recycling-SC
```

If you already cloned the repository, open a terminal in its top-level folder. You should see this README, `pom.xml`, and `src` together. Run the remaining commands from that folder.

### 3. Build the executable JAR

```sh
mvn clean package
```

On the first build, Maven uses the internet to download the dependencies and build plugins. It then compiles the source code, runs the default tests, and packages the app with its runtime libraries.

Wait for **BUILD SUCCESS**. Open the newly created `target` folder and look for **`community-recycling-1.0.0.jar`**. This is the executable to run or include in the assignment submission. Maven also creates an `original-` backup during packaging.

### 4. Run the application

From the project folder, run this command.

```sh
java -jar target/community-recycling-1.0.0.jar
```

The **Community Waste and Recycling Manager** window should open on the **Resident** tab with **Ready** at the bottom. Use **Resident** to book a pickup and **Collection records** to view pickups.

**On Windows**, you can also open `target` in File Explorer and double-click `community-recycling-1.0.0.jar` if Windows associates JAR files with Java 17 or newer. To run it on another computer, copy that JAR there, open a terminal in the folder containing it, and run `java -jar community-recycling-1.0.0.jar`. That computer only needs Java 17 or newer and a desktop display.

## Build with IntelliJ IDEA

1. Clone the repository as described in step 2. In IntelliJ IDEA, choose **File > Open**, select the `pom.xml` next to this README, and open it as a project.
2. Under **File > Project Structure > Project**, select JDK 17 or 21 as the project SDK. Allow IntelliJ to finish loading the Maven project.
3. Open **View > Tool Windows > Maven**. Expand **community-recycling > Lifecycle**. Double-click **clean**, wait for it to finish, then double-click **package**. [Maven tool window guide](https://www.jetbrains.com/help/idea/maven-projects-tool-window.html)
4. After **BUILD SUCCESS**, open `target` in the project folder. Run `community-recycling-1.0.0.jar` using step 4 above.

## Troubleshooting

| What you see | What to do |
| --- | --- |
| `mvn` is not recognized or the command is missing | Install Maven, add its `bin` folder to your `PATH`, and open a new terminal. You can also build with IntelliJ's bundled Maven. |
| `release version 17 not supported` or `UnsupportedClassVersionError` | Run `mvn -version` to check the build JDK and `java -version` to check the runtime. Both must use Java 17 or newer. See the PowerShell example below. |
| Maven reports that there is no POM in this directory | Open the project folder containing this README and the root `pom.xml`, then repeat step 3. |
| `Unable to access jarfile` | Check that step 3 ended with `BUILD SUCCESS` and that `target/community-recycling-1.0.0.jar` exists. Run the step 4 command from the same project folder. |
| Double-clicking the JAR opens an archive or no window appears | Run the step 4 command in a terminal so you can see any Java error message. |

If PowerShell selects an older Java version, replace the example path below with your installed JDK folder. These settings apply to the current terminal session.

```powershell
$env:JAVA_HOME = 'C:\path\to\your\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
mvn -version
```
