//package com.ayatech.academy;
//
//import com.ayatech.academy.entity.Appointment;
//import com.ayatech.academy.entity.Invoice;
//import com.ayatech.academy.entity.TrainingService;
//import com.ayatech.academy.entity.User;
//import com.ayatech.academy.repository.AppointmentRepository;
//import com.ayatech.academy.repository.TrainingServiceRepository;
//import com.ayatech.academy.repository.UserRepository;
//import com.ayatech.academy.service.AppointmentService;
//import com.ayatech.academy.service.InvoiceService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//@SpringBootTest
//class AcademyApplicationTests {
//
//	@Test
//	void contextLoads() {
//	}
//
//}



package com.ayatech.academy;

import com.ayatech.academy.entity.Appointment;
import com.ayatech.academy.entity.Invoice;
import com.ayatech.academy.entity.TrainingService;
import com.ayatech.academy.entity.User;
import com.ayatech.academy.repository.AppointmentRepository;
import com.ayatech.academy.repository.TrainingServiceRepository;
import com.ayatech.academy.repository.UserRepository;
import com.ayatech.academy.service.AppointmentService;
import com.ayatech.academy.service.InvoiceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AcademyApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TrainingServiceRepository serviceRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Test
    void contextLoads() {
        assertNotNull(invoiceService);
        assertNotNull(appointmentService);
    }

    @Test
    void testInvoiceBusinessCalculation() {
        User student = userRepository.findByEmail("studentHuda@ayatech.com").orElseThrow();
        List<TrainingService> services = serviceRepository.findAll();
        assertFalse(services.isEmpty());

        TrainingService firstService = services.get(0);
        // Apply 20% discount + 10% tax
        Invoice invoice = invoiceService.generateInvoice(
                student.getId(),
                List.of(firstService.getId()),
                20.0,
                "adminAyat@ayatech.com"
        );

        double expectedAfterDiscount = firstService.getPrice() * 0.80;
        double expectedTax = Math.round((expectedAfterDiscount * 0.10) * 100.0) / 100.0;
        double expectedTotal = Math.round((expectedAfterDiscount + expectedTax) * 100.0) / 100.0;

        assertEquals(expectedTotal, invoice.getTotalAmount());
    }

    @Test
    void testBulkAppointmentAction() {
        User student = userRepository.findByEmail("studentHuda@ayatech.com").orElseThrow();
        User instructor = userRepository.findByEmail("instructorSalah@ayatech.com").orElseThrow();
        TrainingService service = serviceRepository.findAll().get(0);

        Appointment tempApp = new Appointment();
        tempApp.setStudent(student);
        tempApp.setInstructor(instructor);
        tempApp.setService(service);
        tempApp.setAppointmentTime(LocalDateTime.now().plusDays(3));
        tempApp.setStatus("PENDING");
        Appointment saved = appointmentRepository.save(tempApp);

        int updated = appointmentService.executeBulkAction(List.of(saved.getId()), "CONFIRMED", "adminAyat@ayatech.com");
        assertEquals(1, updated);

        // Clean up temporary test record
        appointmentService.executeBulkAction(List.of(saved.getId()), "DELETE", "adminAyat@ayatech.com");
    }

    @Test
    void testPublicServicesApiEndpoint() throws Exception {
        mockMvc.perform(get("/services/api"))
                .andExpect(status().isOk());
    }
}
