package org.example.service.validator;

import org.example.exceptions.ValidationException;
import org.example.models.User;

public class UserValidator implements Validator<User> {

    @Override
    public void validate(User user) {
        StringBuilder errors = new StringBuilder();

        if (user.getId() <= 0)
            errors.append("Id must be positive.\n");
        if (user.getName() == null || user.getName().isBlank())
            errors.append("Name must not be empty.\n");
        else if (user.getName().contains(","))
            errors.append("Name must not contain commas.\n");
        if (user.getPassword() == null || user.getPassword().isBlank())
            errors.append("Password must not be empty.\n");
        else if (user.getPassword().contains(","))
            errors.append("Password must not contain commas.\n");

        if (!errors.isEmpty())
            throw new ValidationException(errors.toString().trim());
    }
}