package com.seweb.reciperecommender.service;

import com.seweb.reciperecommender.model.Recipe;
import com.seweb.reciperecommender.model.RecipeForm;
import com.seweb.reciperecommender.model.UserForm;
import com.seweb.reciperecommender.model.UserProfile;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class XmlDataService {

    private static final Path XML_PATH = Path.of("data", "app-data.xml");
    private static final Path XSD_PATH = Path.of("data", "app-data.xsd");
    private static final Path XSL_PATH = Path.of("data", "recipes-view.xsl");

    public synchronized List<Recipe> getAllRecipes() {
        try {
            Document doc = loadValidatedDocument();
            NodeList recipes = (NodeList) xpath().evaluate("/appData/recipes/recipe", doc, XPathConstants.NODESET);
            List<Recipe> result = new ArrayList<>();
            for (int i = 0; i < recipes.getLength(); i++) {
                result.add(toRecipe(recipes.item(i)));
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Could not read recipes from XML", e);
        }
    }

    public synchronized List<UserProfile> getAllUsers() {
        try {
            Document doc = loadValidatedDocument();
            NodeList users = (NodeList) xpath().evaluate("/appData/users/user", doc, XPathConstants.NODESET);
            List<UserProfile> result = new ArrayList<>();
            for (int i = 0; i < users.getLength(); i++) {
                result.add(toUser(users.item(i)));
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Could not read users from XML", e);
        }
    }

    public synchronized UserProfile getFirstUser() {
        return getAllUsers().stream().findFirst().orElse(null);
    }

    public synchronized void addRecipe(RecipeForm form) {
        try {
            Document doc = loadValidatedDocument();
            Element recipesElement = (Element) xpath().evaluate("/appData/recipes", doc, XPathConstants.NODE);

            int nextId = getAllRecipes().size() + 1;
            Element recipe = doc.createElement("recipe");
            recipe.setAttribute("id", "r" + nextId);

            appendElement(doc, recipe, "title", form.getTitle().trim());

            Element cuisines = doc.createElement("cuisineTypes");
            appendElement(doc, cuisines, "cuisine", form.getCuisineOne().trim());
            appendElement(doc, cuisines, "cuisine", form.getCuisineTwo().trim());
            recipe.appendChild(cuisines);

            appendElement(doc, recipe, "difficulty", form.getDifficulty().trim());
            recipesElement.appendChild(recipe);

            saveDocument(doc);
        } catch (Exception e) {
            throw new RuntimeException("Could not save recipe to XML", e);
        }
    }

    public synchronized boolean addUser(UserForm form) {
        try {
            Document doc = loadValidatedDocument();
            Element usersElement = (Element) xpath().evaluate("/appData/users", doc, XPathConstants.NODE);

            String name = form.getName().trim();
            String surname = form.getSurname().trim();
            String skill = form.getCookingSkillLevel().trim();
            String preferredCuisine = form.getPreferredCuisine().trim();

            // Avoid storing exact duplicate user profiles in XML.
            for (UserProfile existingUser : getAllUsers()) {
                if (normalize(existingUser.getName()).equals(normalize(name))
                        && normalize(existingUser.getSurname()).equals(normalize(surname))
                        && normalize(existingUser.getCookingSkillLevel()).equals(normalize(skill))
                        && normalize(existingUser.getPreferredCuisine()).equals(normalize(preferredCuisine))) {
                    return false;
                }
            }

            int nextId = getAllUsers().size() + 1;
            Element user = doc.createElement("user");
            user.setAttribute("id", "u" + nextId);

            appendElement(doc, user, "name", name);
            appendElement(doc, user, "surname", surname);
            appendElement(doc, user, "cookingSkillLevel", skill);
            appendElement(doc, user, "preferredCuisine", preferredCuisine);
            usersElement.appendChild(user);

            saveDocument(doc);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Could not save user to XML", e);
        }
    }

    // Requirement 6: XPath recommendation by first user's skill.
    public synchronized List<Recipe> recommendByFirstUserSkill() {
        try {
            Document doc = loadValidatedDocument();
            String expr = "/appData/recipes/recipe[difficulty = /appData/users/user[1]/cookingSkillLevel]";
            return evaluateRecipeList(doc, expr);
        } catch (Exception e) {
            throw new RuntimeException("Could not generate recommendations by skill", e);
        }
    }

    // Requirement 7: XPath recommendation by first user's skill + preferred cuisine.
    public synchronized List<Recipe> recommendByFirstUserSkillAndCuisine() {
        try {
            Document doc = loadValidatedDocument();
            String expr = "/appData/recipes/recipe[difficulty = /appData/users/user[1]/cookingSkillLevel and " +
                    "cuisineTypes/cuisine = /appData/users/user[1]/preferredCuisine]";
            return evaluateRecipeList(doc, expr);
        } catch (Exception e) {
            throw new RuntimeException("Could not generate recommendations by skill and cuisine", e);
        }
    }

    public synchronized Optional<Recipe> getRecipeById(String recipeId) {
        try {
            Document doc = loadValidatedDocument();
            XPathExpression exp = xpath().compile("/appData/recipes/recipe[@id='" + safeForXPath(recipeId) + "']");
            Node node = (Node) exp.evaluate(doc, XPathConstants.NODE);
            return node == null ? Optional.empty() : Optional.of(toRecipe(node));
        } catch (Exception e) {
            throw new RuntimeException("Could not get recipe details", e);
        }
    }

    public synchronized List<Recipe> getRecipesByCuisine(String cuisine) {
        try {
            Document doc = loadValidatedDocument();
            String expr = "/appData/recipes/recipe[cuisineTypes/cuisine='" + safeForXPath(cuisine) + "']";
            return evaluateRecipeList(doc, expr);
        } catch (Exception e) {
            throw new RuntimeException("Could not filter recipes by cuisine", e);
        }
    }

    public synchronized String transformRecipesWithXsl(String selectedUserId) {
        try {
            Document doc = loadValidatedDocument();

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer(new StreamSource(XSL_PATH.toFile()));
            transformer.setParameter("selectedUserId", selectedUserId);
            transformer.setOutputProperty(OutputKeys.METHOD, "html");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));
            return writer.toString();
        } catch (Exception e) {
            throw new RuntimeException("Could not transform XML with XSL", e);
        }
    }

    public synchronized List<String> getCuisineOptions() {
        Set<String> cuisines = new LinkedHashSet<>();
        for (Recipe recipe : getAllRecipes()) {
            cuisines.add(recipe.getCuisineOne());
            cuisines.add(recipe.getCuisineTwo());
        }
        return new ArrayList<>(cuisines);
    }

    private List<Recipe> evaluateRecipeList(Document doc, String expression) throws Exception {
        NodeList recipes = (NodeList) xpath().evaluate(expression, doc, XPathConstants.NODESET);
        List<Recipe> result = new ArrayList<>();
        for (int i = 0; i < recipes.getLength(); i++) {
            result.add(toRecipe(recipes.item(i)));
        }
        return result;
    }

    private Recipe toRecipe(Node recipeNode) {
        Element e = (Element) recipeNode;
        return new Recipe(
                e.getAttribute("id"),
                text(e, "title"),
                text(e, "cuisineTypes/cuisine[1]"),
                text(e, "cuisineTypes/cuisine[2]"),
                text(e, "difficulty")
        );
    }

    private UserProfile toUser(Node userNode) {
        Element e = (Element) userNode;
        return new UserProfile(
                e.getAttribute("id"),
                text(e, "name"),
                text(e, "surname"),
                text(e, "cookingSkillLevel"),
                text(e, "preferredCuisine")
        );
    }

    private String text(Element parent, String path) {
        try {
            return xpath().evaluate(path, parent);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void appendElement(Document doc, Element parent, String name, String value) {
        Element child = doc.createElement(name);
        child.setTextContent(value);
        parent.appendChild(child);
    }

    private String safeForXPath(String value) {
        return value.replace("'", "");
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private Document loadValidatedDocument() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);

        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = schemaFactory.newSchema(XSD_PATH.toFile());
        factory.setSchema(schema);

        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(XML_PATH.toFile());
    }

    private void saveDocument(Document doc) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        transformer.transform(new DOMSource(doc), new StreamResult(XML_PATH.toFile()));

        // Re-parse once to fail early if we wrote invalid XML.
        loadValidatedDocument();
    }

    private XPath xpath() {
        return XPathFactory.newInstance().newXPath();
    }
}
