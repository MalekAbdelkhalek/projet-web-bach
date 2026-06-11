package com.example.web.contactConfig;

import com.example.web.email.EmailSender;
import com.example.web.email.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ContactService {
    private final ContactDao contactDao;
    private final EmailService emailService;



    public ContactService(ContactDao contactDao, EmailService emailService) {
        this.contactDao = contactDao;
        this.emailService = emailService;
    }
    public int insertContact(Contact contact) {
        int result = contactDao.insertContact(contact);
        emailService.sendContact(contact.getEmail(),contact.getSubject(),contact.getMessage());
        if (result != 1) {
            throw new IllegalStateException("oops something went wrong");
        }
        return result;
    }
}
