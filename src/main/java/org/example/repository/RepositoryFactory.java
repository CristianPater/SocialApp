package org.example.repository;

import org.example.models.Friendship;
import org.example.models.User;
import org.example.service.validator.Validator;   // adjust to where your Validator lives

public class RepositoryFactory {

    private final RepositoryConfig config;
    private final RepositoryType type;

    public RepositoryFactory(RepositoryConfig config) {
        this.config = config;
        this.type = config.getType();      // read once: both repos use the same type
    }

    /**
     * Creates the repository based on the correct type
     *
     * @param validator used for data validation from file
     * @return the correct repository class
     */
    public Repository<Integer, User> createUserRepository(Validator<User> validator) {
        return switch (type) {
            case MEMORY   -> new InMemoryRepo<>();
            case FILE     -> new UserRepo(config.getUsersFile(), validator);
            case DATABASE -> new UserDBRepository(validator, config.getDbUrl(),
                    config.getDbUser(), config.getDbPassword());
        };
    }

    public Repository<Integer, Friendship> createFriendshipRepository(Validator<Friendship> validator) {
        return switch (type) {
            case MEMORY   -> new InMemoryRepo<>();
            case FILE     -> new FriendshipRepo(config.getFriendshipsFile(), validator);
            case DATABASE -> new FriendshipDBRepository(validator, config.getDbUrl(),
                    config.getDbUser(), config.getDbPassword());
        };
    }
}
