package org.example.models.response;

import org.example.models.Address;
import org.example.models.Company;


public record UserResponse(
        Integer id,
        String name,
        String username,
        String email,
        Address address,
        String phone,
        String website,
        Company company
) {
}
