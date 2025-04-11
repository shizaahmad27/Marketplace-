![AsGoodAsNew1.png](imagets/AsGoodAsNew1.png)

## **Description**

***As Good As New*** is a straightforward marketplace where quality used items find new homes. The platform connects buyers with sellers, making second-hand shopping simple and reliable. With features for posting items, purchasing, reserving, and saving favorites, plus a built-in messaging system, ***As Good As New*** makes trading pre-owned goods efficient and trustworthy.


## Info

The task involves developing a full-stack web application for a e commerce platform as part of the IDATT2105 course “Fullstack application development” in 2. The application must include a Vue.js frontend, a Java and Spring Boot backend, and utilize a SQL database. The platform should enable users to create, buy, reserve and bookmark posts, as well as communicate via a messagservice to ensure smooth trade.

# Backend setup

### **Cloning with git:**

Please make sure that you have Git downloaded. To clone with Git you can either use HTTPS or SSH link.

You can find these under the “code” button on our git project.

![Skjermbilde 2025-04-02 kl. 13.03.31.png](imagets/Skjermbilde_2025-04-02_kl._13.03.31.png)

Then open a terminal and navigate to the location you want to clone the project(1) or go to that location and type cmd into the navigation in File Explorer(2)

**Downloading zip**

To download the zip file you can click the little download icon next to the clone icon and click on zip:

![Skjermbilde 2025-04-11 kl. 04.18.42.png](imagets/Skjermbilde_2025-04-11_kl._04.18.42.png)

### Setup

1. Make sure you are connected to NTNUs internet eudoram. This can be done through the Cisco AnyConnet VPN.
2. Install Docker and follow the instructions. Docker must be installed and running

![Skjermbilde 2025-04-02 kl. 12.57.03.png](imagets/Skjermbilde_2025-04-02_kl._12.57.03.png)

You can see that the engine is running in the lower left corner.

To run docker enter in terminal:

```xml
docker-compose up --build
```

## Database Configuration

To run this application, you need to set the following environment variables:

- SPRING_DATASOURCE_URL
- SPRING_DATASOURCE_USERNAME
- SPRING_DATASOURCE_PASSWORD

Contact the project maintainers to obtain these values. You can reach us here:

- Shizaa@stud.ntnu.no
- Sofiash@stud.ntnu.no
- Josefiar@stud.ntnu.no
- Nathalga@stud.ntnu.no

Go to AganApplication.java. Run this application by clicking on the green arrow.

![Skjermbilde 2025-04-11 kl. 03.56.50.png](imagets/Skjermbilde_2025-04-11_kl._03.56.50.png)

This will fail.

Click on edit configurations in the upper right corner

![Skjermbilde 2025-04-10 kl. 13.11.06.png](imagets/Skjermbilde_2025-04-10_kl._13.11.06.png)

This will open this page

![Skjermbilde 2025-04-11 kl. 03.59.37.png](imagets/Skjermbilde_2025-04-11_kl._03.59.37.png)

Click on modify Options

![Skjermbilde 2025-04-10 kl. 13.20.24.png](imagets/Skjermbilde_2025-04-10_kl._13.20.24.png)

Click on Enviroment Variabales
![Skjermbilde 2025-04-10 kl. 13.19.03.png](imagets/big_enviroment.png)

![Skjermbilde 2025-04-10 kl. 13.11.45.png](imagets/enviroment.png)


Paste in the database source and credentials given to you by us.

![Skjermbilde 2025-04-11 kl. 04.00.36.png](imagets/here.png)

Click on apply, then run.

![Skjermbilde 2025-04-10 kl. 13.21.35.png](imagets/ok.png)

You can alternatively navigate to the root of the project and run the command

```
mvn spring-boot:run

```

in the root of the backend project. bbnvm

![Skjermbilde 2025-04-11 kl. 04.25.46.png](imagets/docker.png)

## Potential errors:

If you are trying to connect to a datasource and it fails, you might need to install driver files. You do this by clicking install driver files.

If the port is already in use, use this commando and then run again.
```xml
kill -9 $(lsof -ti:8080)
```
## Testing

To run tests in the backend navigate to folder ‘Backend’, and run the command:

```xml
mvn test
```

In the folder target/cite/jacoco there is a index.html file. If you run this you see our test coverage

```xml
mvn verify
```

# Frontend Setup

Navigate to the frontend folder in your terminal, using cd frontend.

After opening the project you need to install the node modules. There is no need to install them one by one ad they are listed in package.json. To install them you need to run:

```
npm install
npm run dev
```

If you do this, it should look like this.

![Skjermbilde 2025-04-11 kl. 04.33.39.png](imagets/localhost.png)

Command + click on the link.

### Cypress testing

Setup

Open terminal and run these commands in this order:
```xml

npm install cypress --save-dev

npx cypress install

npm install --save-dev cypress-file-upload
```

Run

Cypress tests can be executed in two main ways. Through the terminal or via the Cypress Test Runner (GUI). When running tests in the terminal, all test files are executed automatically, and the results are displayed directly in the console, ideal for automated pipelines or quick checks. Alternatively, the Cypress Test Runner provides a visual interface where individual tests can be selected and run interactively. This mode simulates user interactions directly within the application, making it easier to debug and visually confirm behavior in real-time.

 

Before any cypress test runs: run AganApplication file, and n

1. run AganApplication file
2. In terminal: npm install dev

Then open a new terminal and run either:

Terminal test run: npx cypress run

Cypress Test Runner (GUI): npx cypress open

- Choose E2E Testing
- Choose browser and Start E2E Testing
- Choose a test and run

Dependencies you might need to install:

npm install vue-i18n

npm install lucide-vue-next

npm install [socket.io](http://socket.io/) @types/socket.io cors

Swagger - If swagger is not found: run mvn clean install or right click on the pom.xml file, maven and reload project

# While running the app

If you want to run the website with admin access you can log in with the following credentials: 

<aside>
💡

**Email**: sofiash@stud.ntnu.no

**password**: sofia123

</aside>

Otherwise you can create a user as normal.