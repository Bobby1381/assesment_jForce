package com.FebSec.Service;

import com.FebSec.Model.Address;
import com.FebSec.Model.User;
import com.FebSec.Repo.AddressRepo;
import com.FebSec.Repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AddressService {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private AddressRepo addressRepo;
    public void addAddress(Long userId, String city, String state, String country, String pinCode, String fullAddress) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Address address = new Address();
        address.setUser(user);
        address.setCity(city);
        address.setState(state);
        address.setCountry(country);
        address.setPinCode(pinCode);
        address.setFullAddress(fullAddress);

        addressRepo.save(address);
    }
}
