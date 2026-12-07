[Build Status](https://hudson.eclipse.org/dex/)

![Dex](https://eclipse.org/dex/img/multicolor-dex.png)

[Eclipse Dex™](https://eclipse.org/dex) is an OMA Lightweight M2M server and client Java implementation.

[What is OMA LWM2M ?](http://www.openmobilealliance.org/wp/overviews/lightweightm2m_overview.html)  
[The specification](http://openmobilealliance.org/release/LightweightM2M/V1_0_2-20180209-A/OMA-TS-LightweightM2M-V1_0_2-20180209-A.pdf).  
[Object and Resource Registry](http://www.openmobilealliance.org/wp/OMNA/LwM2M/LwM2MRegistry.html).  

Dex provides libraries which help people to develop their own Lightweight M2M server and client.  
The project also provides a client, a server and a bootstrap server demonstration as an example of the Dex API and for testing purpose.

[Here](https://github.com/eclipse/dex/wiki/LWM2M-Supported-features) you can see which part of the specification is currently covered by Dex.

The Dex Documentation  is available in our [wiki :blue_book:](https://github.com/eclipse/dex/wiki).

Contact
-------

Join the project mailing list : [subscribe](https://dev.eclipse.org/mailman/listinfo/dex-dev).  
Mail address: dex-dev@eclipse.org.  
Access to [dex-dev archives](https://dev.eclipse.org/mhonarc/lists/dex-dev/).  

Test Server Sandbox
------------

You can try live our servers demos instances:

* The **lwm2m server** at https://dex.eclipseprojects.io/  
   _(coap://dex.eclipseprojects.io:5683  and coaps://dex.eclipseprojects.io:5684)_  
* The **bootstrap server** at https://dex.eclipseprojects.io/bs/  
   _(coap://dex.eclipseprojects.io:5783  and coaps://dex.eclipseprojects.io:5784)_  

(Automatic deployment of master branch)

![Dex](https://eclipse.org/dex/img/capture_for_github.png)

Test Dex Demos locally
-----------------------
Get and run the last binary of our demo **server** :
```
wget https://ci.eclipse.org/dex/job/dex/lastSuccessfulBuild/artifact/dex-server-demo.jar
java -jar ./dex-server-demo.jar
```
Get and run the last binary of our demo **client** :
```
wget https://ci.eclipse.org/dex/job/dex/lastSuccessfulBuild/artifact/dex-client-demo.jar
java -jar ./dex-client-demo.jar
```
Get and run the last binary of our **bootstrap** demo server :
```
wget https://ci.eclipse.org/dex/job/dex/lastSuccessfulBuild/artifact/dex-bsserver-demo.jar
java -jar ./dex-bsserver-demo.jar
```
:information_source: : _All the demos have a `--help` option._

Compile Dex & Run Demos
-------------
Get sources :
```bash
#using ssh
git clone git@github.com:eclipse/dex.git
```
or
```
#using https
git clone https://github.com/eclipse/dex.git

```

Compile it, by running in dex root folder :

```
mvn clean install
```

Run demo **server**:
```
java -jar dex-server-demo/target/dex-server-demo-*-SNAPSHOT-jar-with-dependencies.jar 
```

Connect on Dex demo UI: http://localhost:8080  
Dex server Demo provides a very simple UI to get the list of connected clients and interact with clients resources.

Now you can register a LWM2M client by running our **client** demo:
```
java -jar dex-client-demo/target/dex-client-demo-*-SNAPSHOT-jar-with-dependencies.jar 
```
or trying the [Eclipse Wakaama](http://eclipse.org/wakaama) test client.

You can also try our **bootstrap** demo server:
```
java -jar dex-bsserver-demo/target/dex-bsserver-demo-*-SNAPSHOT-jar-with-dependencies.jar 
```

Let's start to code !
---------------------
Now you played a bit with our demo, you should start to code your own server or client using our [Getting-started](https://github.com/eclipse/dex/wiki/Getting-started) guide.
