package utilities;

import java.io.File;
import java.io.IOException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonReader {

    private JsonNode rootNode;

    public JsonReader(String filePath) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            rootNode = mapper.readTree(new File(filePath));

        } catch (IOException e) {
            e.printStackTrace();
        }

    }


    public String getStringValue(String parentNode, String childNode) {
        return rootNode
                .path(parentNode)
                .path(childNode)
                .asText();

    }


    public int getIntValue(String parentNode, String childNode) {

        return rootNode
                .path(parentNode)
                .path(childNode)
                .asInt();

    }


    public String getNestedValue(String... keys) {

        JsonNode currentNode = rootNode;

        for (String key : keys) {

            currentNode = currentNode.path(key);

        }

        return currentNode.asText();

    }
}
