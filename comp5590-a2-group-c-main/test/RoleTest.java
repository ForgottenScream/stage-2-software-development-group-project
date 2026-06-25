package test;
import org.junit.jupiter.api.Test;

import src.Role;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoleTest {
    final Role role = new Role ( "Indiana", "Jones", "00000 111111");

    @Test
    void getFirstName() {
        assertEquals("Indiana", role.getFirstName());
    }

    @Test
    void setFirstName() {
        role.setFirstName("Tony");
        assertEquals("Tony", role.getFirstName());
    }

    @Test
    void getLastName() {
        assertEquals("Jones", role.getLastName());
    }

    @Test
    void setLastName() {
        role.setLastName("Stark");
        assertEquals("Stark", role.getLastName());
    }

    @Test
    void getPhoneNumber() {
        assertEquals("00000 111111", role.getPhoneNumber());
    }

    @Test
    void setPhoneNumber() {
        role.setPhoneNumber("11111 222222");
        assertEquals("11111 222222", role.getPhoneNumber());
    }
}