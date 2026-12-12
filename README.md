Repository link: <https://github.com/HishamC24/JavaEquipmentProject>

# How to run

## UI run

mvn clean javafx:run

## Test run

mvn clean test

## API run

mvn clean spring-boot:run
then go to: http://localhost:8080/api/equipment
or one of these with queries:
http://localhost:8080/api/equipment?type=Laptop
http://localhost:8080/api/equipment?availableOnly=true
http://localhost:8080/api/equipment/101
http://localhost:8080/api/equipment/101/availability
http://localhost:8080/api/users/1/activity

_(you can also run either without `clean`)_
