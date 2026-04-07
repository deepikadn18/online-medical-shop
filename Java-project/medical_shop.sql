CREATE DATABASE medical_shop;
USE medical_shop;
CREATE TABLE medical_products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(100),
    category VARCHAR(50),
    medicine_type VARCHAR(20), -- HUMAN or PET
    price DOUBLE,
    stock INT
);
CREATE TABLE cart (
    product_id INT,
    quantity INT
);
CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    total_amount DOUBLE,
    discount DOUBLE,
    final_amount DOUBLE,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
INSERT INTO medical_products VALUES
(101,'Paracetamol 500mg','Tablet','HUMAN',25,120),
(102,'Ibuprofen 400mg','Tablet','HUMAN',45,80),
(103,'Azithromycin 500mg','Tablet','HUMAN',110,60),
(104,'Vitamin B-Complex','Supplement','HUMAN',95,70),
(105,'Cough Syrup','Syrup','HUMAN',120,50),
(106,'Antacid Gel','Gel','HUMAN',85,90),
(107,'Insulin Injection','Injection','HUMAN',450,30),
(108,'Calcium Tablets','Supplement','HUMAN',140,75),
(109,'Digital Thermometer','Equipment','HUMAN',250,25),
(110,'Hand Sanitizer 500ml','Hygiene','HUMAN',90,150);
INSERT INTO medical_products VALUES
(201,'Dog Deworming Tablet','Tablet','PET',90,40),
(202,'Pet Multivitamin Syrup','Syrup','PET',180,35),
(203,'Tick & Flea Spray','Spray','PET',250,20),
(204,'Pet Calcium Powder','Supplement','PET',200,30),
(205,'Dog Antibiotic Tablets','Tablet','PET',160,25),
(206,'Cat Hairball Remedy','Gel','PET',220,15),
(207,'Pet Shampoo (Medicated)','Hygiene','PET',300,20),
(208,'Pet Ear Cleaning Drops','Drops','PET',140,30),
(209,'Dog Pain Relief Syrup','Syrup','PET',190,25),
(210,'Pet Vitamin Chewables','Supplement','PET',260,40);
SELECT * FROM medical_products;
show databases;
SELECT @@hostname AS host, @@port AS port, USER() AS user, DATABASE() AS db;




