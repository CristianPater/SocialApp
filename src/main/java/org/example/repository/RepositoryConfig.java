package org.example.repository;

import org.example.exceptions.RepositoryException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Properties;

public class RepositoryConfig {

    private static final String RESOURCE = "/config.properties";
    private final Properties properties = new Properties();

    public RepositoryConfig() {
        try (InputStream in = RepositoryConfig.class.getResourceAsStream(RESOURCE)) {
            if (in == null)
                throw new RepositoryException(
                        "Configuration file not found: " + RESOURCE
                                + " (expected in src/main/resources)");
            properties.load(in);
        } catch (IOException e) {
            throw new RepositoryException("Cannot read " + RESOURCE, e);
        }
    }

    /**
     * Return the type of Repository being used
     *
     * @return the type of Repository mentioned in the config file
     * @throws RepositoryException if the type is unknown
     */
    public RepositoryType getType() {
        String value = require("repository.type");
        try {
            return RepositoryType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RepositoryException("Unknown repository.type '" + value
                    + "'. Valid values: " + Arrays.toString(RepositoryType.values()));
        }
    }

    public String getUsersFile()       { return require("repository.users.file"); }
    public String getFriendshipsFile() { return require("repository.friendships.file"); }
    public String getDbUrl()           { return require("db.url"); }
    public String getDbUser()          { return require("db.user"); }
    public String getDbPassword()      { return require("db.password"); }

    /**
     * Return the value from the config files based on the string key.
     *
     * @param key, the string value from the config files
     * @return the value of said key from the config files
     * @throws RepositoryException if there is missing values from file
     */
    private String require(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank())
            throw new RepositoryException("Missing configuration value: " + key);
        return value.trim();
    }
}