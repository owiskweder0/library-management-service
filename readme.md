<!-----



Conversion time: 0.862 seconds.


Using this Markdown file:

1. Paste this output into your source file.
2. See the notes and action items below regarding this conversion run.
3. Check the rendered output (headings, lists, code blocks, tables) for proper
   formatting and use a linkchecker before you publish this page.

Conversion notes:

* Docs to Markdown version 1.0β44
* Sun Aug 24 2025 08:23:27 GMT-0700 (PDT)
* Source doc: LibraryManagement
----->



### **Library Management System API**

The solution has been implemented using Spring Boot to create a RESTful API for a simple library management system.


### **How to Run**

To run the project, you need the following:



* Recommended Java 17 (JDK Corretto-17 17.0.16)
* Docker
* Docker Compose

Follow these steps:



1. Run the Docker Compose file to get the PostgreSQL database instance.
    * *Note: The configuration for the database and application secrets is not production-ready. Proper secret management can be done using tools like Vault and Kubernetes secrets. Similarly, application properties should be externalized in a ConfigMap.*
2. Run the Spring Boot service.
    * You can either build the JAR file using mvn clean install and run it, or start the application directly with mvn spring-boot:run.

To use the APIs, the application must be running. You can access the API documentation via Swagger UI at: [http://localhost:8080/swagger-ui/index.html](https://www.google.com/search?q=http://localhost:8080/swagger-ui/index.html)


### **Database**

The selected database is **PostgreSQL**. The reason behind this choice is its support for **transaction-level advisory locks**. This feature is critical for fulfilling the requirement that "no more than one member is borrowing the same book (same book ID) at a time."

This solution handles the following concurrency scenarios:



* Multiple instances of the same service trying to book the same book at the same time. The strong consistency here is delegated to the database level.
* Two or more threads trying to book the same book at the same time.

The solution relies on a single, primary PostgreSQL database instance for its distributed locking mechanism and does not directly support scenarios where writes are distributed across multiple independent database replicas.

*Other possible solutions include using Redis for distributed locking; however, for simplicity and ease of running the project, this approach was not chosen.*

The database model is normalized, and proper constraints and indexes were set up.


### **Architectural Decisions**



* **API Design:** **HATEOAS** was used to build the API. The decision to use HATEOAS was to demonstrate how to build an API that informs clients on how to use it, decoupling the client from the server URIs, and following RESTful maturity standards. This comes with the cost of network overhead, which should be discussed on a case-by-case basis. Building the resource at the controller level was done due to time constraints; in a production environment, a dedicated component should be implemented.
* **Exception Handling:** Exception handling was implemented to catch almost all edge cases. A more detailed API for errors would be required for a production-quality system.
* **Validation:** Business rule validation was included within the same service class due to the project's simplicity. In a production environment, proper validation classes should be implemented for better adherence to **SOLID principles**.
* **Folder Structure:** The folder structure is based on functionality (service, dto, repo, etc.) because this is a very simple application. In larger production-ready systems, a module-based approach organized by feature and business domain is preferred.
* **Locking:** The locking was invoked manually. Using **Aspect-Oriented Programming (AOP)** in a production system would be a better approach.


### **Future Improvements & Production Readiness**

The current solution is a showcase and should not be considered production-ready. The following improvements are necessary:



* The service is missing proper logging and observability.
* No database schema versioning was implemented (e.g., Liquibase or Flyway).
* No integration testing was implemented.


### **Deployment & CI/CD (in a nutshell)**

For a production environment, the following would be implemented:



* The application should include a Dockerfile to facilitate easy containerization.
* A multi-branch Jenkins pipeline could be used with the following stages:
    * Clone
    * Build and run the unit tests
    * Sonarqube scan (for code smells, duplications, test coverage thresholds, and ensuring all exceptions are tested)
    * Quality Gate
    * Building the Docker image (optimized to avoid pulling resources from scratch on every change)
    * Publish the built container
* The system should run on **Kubernetes** for orchestration, service discovery, and auto-scaling.
* **ArgoCD** should be used to allow developers to deploy without direct dependency on DevOps.


### **Acknowledgment**

This solution was completed solely by me, with minimal use of a free browser-based AI to reduce development time. The majority of the architecture and code were designed and written manually. My day-to-day use of AI is minimal and close to zero, complying with banking regulations.
