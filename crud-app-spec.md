# Product Inventory: CRUD App Spec

## Project Description
Product Inventory is a small Spring Boot web application for managing the items a shop keeps in stock. Each product has a name, category, price, and stock level. Data is stored in memory, and the UI is rendered server-side with Thymeleaf. The app follows the Controller-Service-Repository pattern and uses Jakarta Bean Validation on the Product entity.

## Functional Requirements
- REQ-1: The system shall let a user create a new product by submitting a form with name, category, price, and stock.
- REQ-2: The system shall display all products in a table, and shall show a single product's details on its own page.
- REQ-3: The system shall let a user edit an existing product through a form pre-filled with its current values.
- REQ-4: The system shall let a user delete a product from the list, after which it no longer appears in the table.
- REQ-5: The system shall reject invalid create and edit submissions (blank name, missing category, price below 0.01, negative stock) and show an error message beside each invalid field.
- REQ-6: The system shall show a friendly not-found page when a user requests, edits, or deletes a product ID that does not exist.
