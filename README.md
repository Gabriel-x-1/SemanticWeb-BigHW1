# Recipe Recommender Web App (SEWEB HW1)

Java web application for recommending recipes using XML, XSD, XSL, XPath, and XQuery-style XPath filtering.

## Team
- Bilciurescu Gabriel-Cosmin 1241EA
- Iubitu Mara-Alexandra 1241EA

## Contribution Of Each Member
- Bilcirescu Gabriel: Project setup, XML/XSD/XSL integration, and backend logic.
- Iubitu Mara: Dataset checks, UI polishing, testing and UI implementation.

## Public Repository Link
- https://github.com/Gabriel-x-1/SemanticWeb-BigHW1

## Assignment Requirements Coverage
1. **Scraped input data**:
   - 24 recipe titles were taken from the BBC Good Food page: https://www.bbcgoodfood.com/recipes/collection/budget-autumn
   - Cuisine types and difficulty levels were assigned randomly from predefined values.
   - Data file: `data/app-data.xml`

2. **DTD/XSD**:
   - XSD schema created for full XML structure and constraints.
   - File: `data/app-data.xsd`

3. **Read recipes in memory + show in UI**:
   - Recipes are loaded from XML via DOM/XPath in `XmlDataService`.
   - Displayed on home page table.

4. **Add recipe form + validate + save to XML**:
   - Form with validation in `RecipeForm` and controller.
   - Saved into XML and persisted to file.

5. **Insert user data + save to XML**:
   - User form in home page.
   - Saved to XML file.

6. **Recommend by cooking skill level (first user)**:
   - XPath query implemented in service method `recommendByFirstUserSkill()`.

7. **Recommend by cooking skill + preferred cuisine (first user)**:
   - XPath query implemented in service method `recommendByFirstUserSkillAndCuisine()`.

8. **Display recipes with XSL + yellow/green background rule**:
   - XSL file transforms XML data to HTML table.
   - Matching skill rows: pastel yellow.
   - Non-matching rows: pastel green.
   - User can be selected for this view.

9. **View full details of one recipe**:
   - XPath filter by ID, route: `/recipes/{id}`.

10. **List recipes by selected cuisine type**:
    - User selects cuisine in dropdown.
    - XPath filter returns matching recipes.

11. **Nice and intuitive graphical interface**:
    - Pastel pink visual theme with responsive layout.
    - Added subtle animated petals and gradient/blob background.

## Run Locally
1. Make sure Java 17+ and Maven are installed.
2. Run:
   ```bash
   mvn spring-boot:run
   ```
3. Open:
   - http://localhost:8080

## Main Files
- `src/main/java/com/seweb/reciperecommender/service/XmlDataService.java`
- `src/main/java/com/seweb/reciperecommender/controller/WebController.java`
- `data/app-data.xml`
- `data/app-data.xsd`
- `data/recipes-view.xsl`
- `src/main/resources/templates/index.html`
- `src/main/resources/static/css/style.css`
