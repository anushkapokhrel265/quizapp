package app.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NameTest {

    @Test
    void initials_withMiddleName() {
        Name n = new Name("Keith", "John", "Talbot");
        assertEquals("KJT", n.getInitials());
    }

    @Test
    void initials_withoutMiddleName() {
        Name n = new Name("Alice", "", "Green");
        assertEquals("AG", n.getInitials());
    }
}