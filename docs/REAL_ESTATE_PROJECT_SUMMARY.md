# Spring Boot Real Estate Project - Code Summary

## Domain Models

### Core Entity Classes

#### **Agent.java**
**Purpose:** Represents real estate agents managing properties.

**Fields:**
- `id` (int): Primary key, auto-generated
- `name` (String): Agent's full name (max 100 chars)
- `hireDate` (LocalDate): Date agent was hired
- `yearsExperience` (int): Years of professional experience
- `rating` (double): Agent's performance rating
- `agentType` (AgentType): Enum classifying agent specialty (SALES, RENTAL, COMMERCIAL, RESIDENTIAL, LUXURY)
- `active` (boolean): Whether agent is currently active
- `photoUrl` (String): URL to agent's photo (max 500 chars)
- `propertyAgents` (List<PropertyAgent>): Join table records linking to properties

**Methods:**
- Standard getters/setters
- `getProperties()`: Convenience method extracting Property objects from join table
- `toString()`: Formatted string with hire date, experience, rating, and type
- `equals()` and `hashCode()`: Based on agent ID

**Relationships:**
- One-to-Many with PropertyAgent (mapped from join table side)

---

#### **AgentType.java**
**Purpose:** Enum defining agent specialization types.

**Values:** SALES, RENTAL, COMMERCIAL, RESIDENTIAL, LUXURY

---

#### **Buyer.java**
**Purpose:** Represents property buyers/purchasers.

**Fields:**
- `id` (int): Primary key, auto-generated
- `name` (String): Buyer's name (max 255 chars)
- `birthDate` (LocalDate): Date of birth
- `totalPurchases` (int): Total number of properties purchased
- `avgSpending` (double): Average amount spent per purchase
- `buyerType` (BuyerType): Enum classifying buyer category (INDIVIDUAL, INVESTOR, COMPANY)
- `isSubscribedToNewsletter` (boolean): Newsletter subscription status
- `profilePicUrl` (String): URL to profile picture (max 500 chars)
- `propertyBuyers` (List<PropertyBuyer>): Join table records linking to properties

**Methods:**
- Standard getters/setters
- `getProperties()`: Convenience method extracting Property objects from join table
- `toString()`: Formatted string with birth date, purchase count, average spending, and type
- `equals()` and `hashCode()`: Based on buyer ID

**Relationships:**
- One-to-Many with PropertyBuyer (mapped from join table side)

---

#### **BuyerType.java**
**Purpose:** Enum defining buyer categories.

**Values:** INDIVIDUAL, INVESTOR, COMPANY

---

#### **Property.java**
**Purpose:** Base entity for all real estate properties using single-table inheritance.

**Fields:**
- `id` (int): Primary key, auto-generated
- `title` (String): Property name/title (max 100 chars)
- `listingDate` (LocalDate): When property was listed
- `price` (double): Property selling/rental price
- `sizeSqM` (int): Property size in square meters
- `propertyType` (PropertyType): Enum (APARTMENT, HOUSE, VILLA, COMMERCIAL, PENTHOUSE)
- `available` (boolean): Whether property is available for sale/rental
- `imageUrl` (String): URL to property image (max 500 chars)
- `propertyAgents` (List<PropertyAgent>): Join table records with agents
- `propertyBuyers` (List<PropertyBuyer>): Join table records with buyers

**Methods:**
- Standard getters/setters
- `getAgents()`: Convenience method extracting Agent objects from propertyAgents
- `getBuyers()`: Convenience method extracting Buyer objects from propertyBuyers
- `isLuxury()`: Returns true if instance is LuxuryProperty
- `addAgent(Agent)`: Bidirectional relationship management; prevents duplicates
- `removeAgent(Agent)`: Removes agent link and maintains bidirectional consistency
- `addBuyer(Buyer)`: Bidirectional relationship management; prevents duplicates
- `removeBuyer(Buyer)`: Removes buyer link and maintains bidirectional consistency
- `toString()`: Formatted string with price, size, type, and listing date
- `equals()` and `hashCode()`: Based on property ID

**Relationships:**
- One-to-Many with PropertyAgent (with PERSIST/MERGE cascade and orphan removal)
- One-to-Many with PropertyBuyer (with PERSIST/MERGE cascade and orphan removal)
- Inheritance parent for LuxuryProperty (single-table strategy with discriminator "STANDARD")

**Database Mapping:**
- Inheritance strategy: SINGLE_TABLE with discriminator column `property_class`
- Cascade types: PERSIST, MERGE enable automatic join record persistence
- orphanRemoval=true: Deletes join records when agents/buyers are removed

---

#### **PropertyType.java**
**Purpose:** Enum defining property categories.

**Values:** APARTMENT, HOUSE, VILLA, COMMERCIAL, PENTHOUSE

---

#### **LuxuryProperty.java**
**Purpose:** Specialized Property subclass for premium properties (single-table inheritance).

**Additional Fields:**
- `hasPool` (boolean): Whether property has a swimming pool
- `hasSpa` (boolean): Whether property has spa facilities
- `hasGym` (boolean): Whether property has gym
- `conciergeService` (boolean): Whether concierge service is available
- `viewType` (String): Description of view (e.g., "Ocean View", "Mountain View")
- `numParkingSpots` (int): Number of parking spaces

**Methods:**
- Standard getters/setters for all luxury-specific fields
- Overridden `toString()`: Appends luxury amenities to parent representation

**Database Mapping:**
- @DiscriminatorValue("LUXURY"): Identifies luxury properties in single-table inheritance

**Relationships:**
- Inherits all relationships from Property

---

#### **AppUser.java**
**Purpose:** Empty placeholder class (likely for future user authentication/authorization features).

---

### Join Table Classes

#### **PropertyAgent.java**
**Purpose:** Join entity for many-to-many relationship between Properties and Agents with composite primary key.

**Fields:**
- `id` (PropertyAgentId): Embedded composite key
- `property` (Property): Many-to-One reference with lazy loading
- `agent` (Agent): Many-to-One reference with lazy loading

**Methods:**
- Getters for all fields
- Constructor variants (default and parameterized)
- `equals()` and `hashCode()`: Based on composite ID

**Database Mapping:**
- Table: `property_agent`
- Composite ID uses @EmbeddedId
- @MapsId annotations sync ID fields with foreign keys

---

#### **PropertyAgentId.java**
**Purpose:** Composite key class for PropertyAgent join table.

**Fields:**
- `propertyId` (int): Reference to property ID
- `agentId` (int): Reference to agent ID

**Methods:**
- Getters/setters with Lombok annotations (@Getter, @Setter)
- Constructor variants (default and parameterized)
- `equals()` and `hashCode()`: Based on both ID components

**Implementation:** Implements Serializable for JPA compliance

---

#### **PropertyBuyer.java**
**Purpose:** Join entity for many-to-many relationship between Properties and Buyers with composite primary key.

**Fields:**
- `id` (PropertyBuyerId): Embedded composite key
- `property` (Property): Many-to-One reference with lazy loading
- `agent` (Agent): Many-to-One reference with lazy loading

**Methods:**
- Getters for all fields
- Constructor variants (default and parameterized)
- `equals()` and `hashCode()`: Based on composite ID

**Database Mapping:**
- Table: `property_buyer`
- Composite ID uses @EmbeddedId
- @MapsId annotations sync ID fields with foreign keys
- Constructor initializes PropertyBuyerId from property and buyer IDs

---

#### **PropertyBuyerId.java**
**Purpose:** Composite key class for PropertyBuyer join table.

**Fields:**
- `propertyId` (int): Reference to property ID
- `buyerId` (int): Reference to buyer ID

**Methods:**
- Getters/setters with Lombok annotations (@Getter, @Setter)
- Constructor variants (default and parameterized)
- `equals()` and `hashCode()`: Based on both ID components

**Implementation:** Implements Serializable for JPA compliance

---

## Service Layer

### Service Interfaces

#### **AgentService.java**
**Methods:**
- `getAllAgents()`: Retrieve all agents
- `getAgentById(int id)`: Get specific agent
- `findAgentsByFilters(String namePart, Integer minExperience)`: Filter agents by name and experience
- `saveAgent(Agent agent)`: Persist agent
- `getAgentsByPropertyId(int propertyId)`: Get agents managing specific property
- `deleteAgent(int id)`: Remove agent

---

#### **BuyerService.java**
**Methods:**
- `getAllBuyers()`: Retrieve all buyers
- `getBuyerById(int id)`: Get specific buyer
- `getBuyersByPropertyId(int propertyId)`: Get buyers interested in property
- `saveBuyer(Buyer buyer)`: Persist buyer
- `deleteBuyer(int id)`: Remove buyer

---

#### **PropertyService.java**
**Methods:**
- `getAllProperties()`: Retrieve all properties
- `getPropertiesByType(PropertyType type)`: Filter by property type
- `getPropertiesByPriceRange(double minPrice, double maxPrice)`: Filter by price
- `getAvailableLuxuryProperties()`: Get available luxury properties
- `getPremiumProperties(double minPrice)`: Get premium properties above price threshold
- `getAvailablePropertiesByType(PropertyType type)`: Get available properties of specific type
- `getPropertyById(int id)`: Get specific property
- `saveProperty(Property property)`: Persist property
- `savePropertyWithAssociations(...)`: Save property and link to agents/buyers in single transaction
- `getPropertiesByAgentId(int agentId)`: Get properties managed by agent
- `getPropertiesByBuyerId(int buyerId)`: Get properties purchased by buyer
- `updateProperty(int id, String title, Double price, Integer sizeSqM, Boolean available, String imageUrl)`: Partial update
- `deleteProperty(int id)`: Remove property

---

### Service Implementations

#### **AgentServiceImpl.java**
**Features:**
- Dependency injection via constructor (AgentRepository)
- Comprehensive logging with SLF4J at DEBUG and INFO levels
- Transaction management with @Transactional annotations

**Business Logic:**
- `getAllAgents()`: Logs retrieval count
- `findAgentsByFilters()`: 
  - Validates minExperience ≥ 0 (throws RealEstateException if negative)
  - Filters by name substring (case-insensitive) and minimum experience
  - Logs filter criteria and results
- `getAgentById()`: Throws ResourceNotFoundException if not found
- `saveAgent()`: 
  - Validates rating is between 0-5
  - Validates experience ≥ 0
  - Throws RealEstateException for invalid values
- `deleteAgent()`: 
  - Uses JOIN FETCH query to load agent with property links
  - Prevents deletion if agent manages properties
  - Throws RealEstateException with detailed error message

---

#### **BuyerServiceImpl.java**
**Features:**
- Dependency injection via constructor (BuyerRepository)
- Minimal logging (only property ID operations)
- Transaction management with @Transactional annotations

**Business Logic:**
- `getAllBuyers()`: Direct repository delegation
- `getBuyerById()`: Returns null if not found (no exception)
- `saveBuyer()`: Direct repository delegation
- `deleteBuyer()`: 
  - Uses JOIN FETCH query to load buyer with property links
  - Prevents deletion if buyer associated with properties
  - Throws RealEstateException with detailed error message
  - Logs warnings before throwing exceptions

---

#### **PropertyServiceImpl.java**
**Features:**
- Dependency injection via constructor (PropertyRepository)
- Comprehensive logging at DEBUG and INFO levels
- Transaction management with @Transactional annotations

**Business Logic:**
- `getAllProperties()`: Logs retrieval count
- `getPropertiesByType()`: Delegates to repository
- `getPropertiesByPriceRange()`:
  - Validates minPrice ≥ 0 and maxPrice ≥ 0
  - Validates minPrice ≤ maxPrice
  - Throws RealEstateException for invalid ranges
  - Logs price range and results
- `saveProperty()`:
  - Validates price > 0
  - Validates sizeSqM > 0
  - Throws RealEstateException for invalid values
- `savePropertyWithAssociations()`:
  - Saves property first (generates ID)
  - Iterates through agentIds and buyerIds
  - Uses property.addAgent/addBuyer() for bidirectional linking
  - Re-saves property if associations added
  - Keeps association logic in service layer for proper transaction boundaries
- `updateProperty()`:
  - Partial updates (null fields are skipped)
  - Validates price > 0 if updating price
  - Validates sizeSqM > 0 if updating size
  - Throws ResourceNotFoundException if property not found
- `deleteProperty()`:
  - Uses JOIN FETCH query to load property with buyers
  - Prevents deletion if property has interested buyers
  - Throws RealEstateException with property title in message

---

## Test Classes

#### **AgentServiceImplTest.java**
**Framework:** JUnit 5 with Mockito

**Test Cases:**
1. `findAgentsByFiltersThrowsWhenMinExperienceIsNegative`: Validates error handling
2. `findAgentsByFiltersMatchesByNameAndExperience`: Tests filtering logic
3. `getAgentByIdThrowsWhenAgentDoesNotExist`: Tests exception on missing agent
4. `saveAgentThrowsWhenRatingIsOutsideRange`: Tests rating validation (0-5)
5. `saveAgentThrowsWhenExperienceIsNegative`: Tests experience validation
6. `deleteAgentThrowsWhenAgentHasAssignedProperties`: Tests deletion prevention
7. `deleteAgentDeletesWhenNoAssignedProperties`: Tests successful deletion

**Key Patterns:**
- Mocks AgentRepository
- Tests business rule validation
- Verifies repository interaction with verify()
- Uses helper method buildAgent() for test data

---

#### **BuyerServiceImplTest.java**
**Framework:** JUnit 5 with Mockito

**Test Cases:**
1. `getBuyerByIdReturnsBuyerWhenFound`: Tests successful retrieval
2. `getBuyerByIdReturnsNullWhenNotFound`: Tests null return for missing buyer
3. `saveBuyerDelegatesToRepository`: Tests service delegation
4. `deleteBuyerThrowsWhenBuyerNotFound`: Tests exception on missing buyer
5. `deleteBuyerDeletesWhenBuyerExistsAndHasNoProperties`: Tests successful deletion

**Key Patterns:**
- Mocks BuyerRepository
- Tests null handling
- Verifies transaction boundaries
- Uses helper method buildBuyer() for test data

---

#### **PropertyServiceImplTest.java**
**Framework:** JUnit 5 with Mockito

**Test Cases:**
1. `getPropertiesByPriceRangeThrowsWhenMinPriceIsNegative`: Tests negative price validation
2. `getPropertiesByPriceRangeThrowsWhenMinPriceGreaterThanMaxPrice`: Tests range validation
3. `getPropertiesByPriceRangeReturnsOnlyMatchingProperties`: Tests filtering accuracy
4. `getPropertyByIdThrowsWhenPropertyDoesNotExist`: Tests exception handling
5. `savePropertyThrowsWhenPriceIsZeroOrNegative`: Tests price validation
6. `savePropertyThrowsWhenSizeIsZeroOrNegative`: Tests size validation
7. `deletePropertyThrowsWhenPropertyHasBuyers`: Tests deletion prevention
8. `deletePropertyDeletesWhenPropertyExistsAndHasNoBuyers`: Tests successful deletion

**Key Patterns:**
- Mocks PropertyRepository
- Tests business rule validation extensively
- Verifies repository calls with verify()
- Tests exception throwing and prevention
- Uses helper method buildProperty() for test data

---

## Key Architectural Patterns

### 1. **Join Table Pattern**
- Many-to-many relationships (Property↔Agent, Property↔Buyer) managed via join entities
- Composite keys using @EmbeddedId
- Bidirectional linking maintenance in domain models
- Cascade PERSIST/MERGE with orphan removal for automatic management

### 2. **Single-Table Inheritance**
- Property hierarchy (Property → LuxuryProperty) uses discriminator column
- All properties stored in single `properties` table
- Query polymorphism supported

### 3. **Service Layer Transactions**
- All public methods wrapped with @Transactional
- Read-only queries marked with readOnly=true
- Join-table association management kept at service layer for correct transaction boundaries

### 4. **Business Rule Validation**
- Validation in service layer before persistence
- Custom exceptions: RealEstateException, ResourceNotFoundException
- Comprehensive logging for audit trails

### 5. **Bidirectional Relationship Management**
- addAgent/addBuyer methods prevent duplicates
- removeAgent/removeBuyer maintain consistency on both sides
- Lazy loading (FetchType.LAZY) for performance

### 6. **Test-Driven Validation**
- Comprehensive unit tests covering happy paths and error cases
- Mock repositories isolate business logic
- Tests verify exception throwing and repository interactions

---

## Database Schema Summary

**Tables:**
- `agents`: Agent information with hire_date, years_experience, rating, agent_type
- `buyers`: Buyer information with birth_date, total_purchases, avg_spending, buyer_type
- `properties`: Base property data with property_class discriminator for inheritance
- `property_agent`: Join table (property_id, agent_id) with composite PK
- `property_buyer`: Join table (property_id, buyer_id) with composite PK

**Constraints:**
- Most fields NOT NULL at database level
- Composite keys enforce entity uniqueness in join tables
- Foreign keys enforce referential integrity
- Cascade deletes for join records when parent entities removed
