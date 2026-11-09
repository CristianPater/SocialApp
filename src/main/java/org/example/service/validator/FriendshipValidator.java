package org.example.service.validator;

import org.example.exceptions.ValidationException;
import org.example.models.Friendship;

public class FriendshipValidator implements Validator<Friendship> {

    @Override
    public void validate(Friendship f) {
        StringBuilder errors = new StringBuilder();

        if (f.getId() <= 0)
            errors.append("Id must be positive.\n");
        if (f.getUserId1() <= 0 || f.getUserId2() <= 0)
            errors.append("User ids must be positive.\n");
        if (f.getUserId1() == f.getUserId2())
            errors.append("A user cannot be friends with themselves.\n");

        if (!errors.isEmpty())
            throw new ValidationException(errors.toString().trim());
    }
}