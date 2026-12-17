# legacy bibir client

### Details
the client is based on MavenMCP 1.8.9<br>
you can use bibir launcher from bibir discord server to get a pre-built version<br>
ChestStealer and InvManager are still not working correctly xd
### How to build
Clone the repository and open it in IntelliJ IDEA<br>
wait for it to setup and index<br>
then click "maven", "lifecycle", "package"
### How to launch
after building, you still need to provide classpath to libs:<br>
-cp "libs/guava-17.0.jar;libs/ViaBackwards-5.11.0-downgraded.jar;libs/ViaRewind-4.1.3-downgraded.jar;libs/ViaVersion-5.11.0-downgraded.jar;BibirClient.jar"<br>
(yes guava-17 is not in libs folder, but I'm too lazy to upload it)