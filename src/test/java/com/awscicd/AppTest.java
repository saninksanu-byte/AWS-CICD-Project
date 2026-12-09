package com.awscicd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class AppTest {

    @Test
    void testApplicationRuns() {
        assertDoesNotThrow(() -> App.main(new String[]{}));
    }
}
