\# MyShopingCart – Full Stack E-Commerce Application



A full-stack e-commerce application built using Java, Spring Boot, React.js, MySQL, and Redis.



\## About the Project



MyShopingCart is a learning and portfolio project inspired by modern e-commerce platforms. It demonstrates full-stack development concepts, REST API integration, authentication, product management, and shopping cart functionality.



\## Technology Stack



\### Backend

\- Java 17

\- Spring Boot

\- Spring Data JPA / Hibernate

\- Spring Security

\- Maven

\- MySQL

\- Redis



\### Frontend

\- React.js

\- Vite

\- JavaScript

\- HTML and CSS



\## Features



\- User registration and login

\- Product listing and product details

\- Product variants

\- Shopping cart management

\- Add and update product quantity

\- Checkout functionality

\- Cash on Delivery (COD)

\- Razorpay test-mode payment integration



\## Project Structure



```text

MyShopingCart/

├── myshoppingcart/           # Spring Boot Backend

├── myshoppingcart-frontend/  # React Frontend

├── .gitignore

└── README.md

```



\## Prerequisites



Install the following before running the application:



\- Java 17

\- Maven

\- Node.js and npm

\- MySQL Server 8

\- Docker Desktop (for Redis)



\## Backend Setup



1\. Clone the repository.

2\. Open the `myshoppingcart` folder.

3\. Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties`.

4\. Configure your local MySQL database and credentials.

5\. Add your Razorpay test credentials if you want to test payment integration.

6\. Start the backend:



```bash

mvn spring-boot:run

```



Backend default URL: `http://localhost:8080`



\## Frontend Setup



Open a terminal inside `myshoppingcart-frontend` and run:



```bash

npm install

npm run dev

```



Frontend default URL: `http://localhost:5173`



\## Database



Create a MySQL database named:



```sql

CREATE DATABASE myshoppingcart\_db;

```



Configure the database username and password in your local `application.properties` file.



\## Important Security Note



Never commit real database passwords, API keys, Razorpay secrets, or other sensitive credentials to GitHub.



Use test credentials for payment integration. Do not use this project for real transactions without the required production security and payment configuration.



\## Contributions



Contributions are welcome!



1\. Fork this repository.

2\. Create a new branch.

3\. Make your changes.

4\. Submit a Pull Request.



Please retain the original copyright and license notices when redistributing the project.



\## Author



\*\*Yogesh Kumar\*\*



GitHub: \[@Yogesh071124](https://github.com/Yogesh071124)



Project: \[MyShopingCart](https://github.com/Yogesh071124/MyShopingCart)



\---



This project is continuously evolving and is intended for learning, practice, and portfolio purposes.

