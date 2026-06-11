package com.example.web.contactConfig;

import com.example.web.categoryConfig.CategoryRequest;
import com.example.web.categoryConfig.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("api")
@RequiredArgsConstructor
public class ContactController {
    private final ContactService contactService;
    @PostMapping("add/contactMessage")
    public int insertContact(@RequestBody Contact contact) {
        log.info("controller here");
        return contactService.insertContact(contact);
    }
}
