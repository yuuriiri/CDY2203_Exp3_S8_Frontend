package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceTest {

    @Test
    void defaultConstructorShouldCreateEmptyInvoice() {
        Invoice invoice = new Invoice();
        assertNull(invoice.getId());
        assertNull(invoice.getAppointmentId());
        assertNotNull(invoice.getItems());
        assertTrue(invoice.getItems().isEmpty());
    }

    @Test
    void fullConstructorShouldSetAllFields() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        InvoiceLineItem item = new InvoiceLineItem(1L, InvoiceLineItemType.SERVICE, "Consulta", 1, new BigDecimal("25000"), new BigDecimal("25000"));
        Invoice invoice = new Invoice(1L, 10L, date, new BigDecimal("0.19"),
                new BigDecimal("25000"), new BigDecimal("4750"), new BigDecimal("29750"),
                "Control rutina", List.of(item));

        assertEquals(1L, invoice.getId());
        assertEquals(10L, invoice.getAppointmentId());
        assertEquals(date, invoice.getIssueDate());
        assertEquals(new BigDecimal("0.19"), invoice.getVatRate());
        assertEquals(new BigDecimal("25000"), invoice.getSubtotal());
        assertEquals(new BigDecimal("4750"), invoice.getVatAmount());
        assertEquals(new BigDecimal("29750"), invoice.getTotal());
        assertEquals("Control rutina", invoice.getNotes());
        assertEquals(1, invoice.getItems().size());
    }

    @Test
    void settersShouldUpdateAllFields() {
        Invoice invoice = new Invoice();
        LocalDate date = LocalDate.of(2026, 6, 1);

        invoice.setId(2L);
        invoice.setAppointmentId(20L);
        invoice.setIssueDate(date);
        invoice.setVatRate(new BigDecimal("0.19"));
        invoice.setSubtotal(new BigDecimal("10000"));
        invoice.setVatAmount(new BigDecimal("1900"));
        invoice.setTotal(new BigDecimal("11900"));
        invoice.setNotes("Nota de prueba");
        invoice.setItems(List.of());

        assertEquals(2L, invoice.getId());
        assertEquals(20L, invoice.getAppointmentId());
        assertEquals(date, invoice.getIssueDate());
        assertEquals(new BigDecimal("0.19"), invoice.getVatRate());
        assertEquals(new BigDecimal("10000"), invoice.getSubtotal());
        assertEquals(new BigDecimal("1900"), invoice.getVatAmount());
        assertEquals(new BigDecimal("11900"), invoice.getTotal());
        assertEquals("Nota de prueba", invoice.getNotes());
        assertTrue(invoice.getItems().isEmpty());
    }
}

class AppointmentTest {

    @Test
    void defaultConstructorShouldCreateEmptyAppointment() {
        Appointment appt = new Appointment();
        assertNull(appt.getId());
        assertNull(appt.getPatientId());
        assertNull(appt.getDate());
        assertNull(appt.getTime());
        assertNull(appt.getReason());
        assertNull(appt.getVeterinarian());
    }

    @Test
    void fullConstructorShouldSetAllFields() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        LocalTime time = LocalTime.of(10, 30);

        Appointment appt = new Appointment(1L, 2L, date, time, "Control", "Dr. Soto");

        assertEquals(1L, appt.getId());
        assertEquals(2L, appt.getPatientId());
        assertEquals(date, appt.getDate());
        assertEquals(time, appt.getTime());
        assertEquals("Control", appt.getReason());
        assertEquals("Dr. Soto", appt.getVeterinarian());
    }

    @Test
    void settersShouldUpdateAllFields() {
        Appointment appt = new Appointment();
        LocalDate date = LocalDate.of(2026, 7, 1);
        LocalTime time = LocalTime.of(9, 0);

        appt.setId(5L);
        appt.setPatientId(3L);
        appt.setDate(date);
        appt.setTime(time);
        appt.setReason("Vacunación");
        appt.setVeterinarian("Dra. Ríos");

        assertEquals(5L, appt.getId());
        assertEquals(3L, appt.getPatientId());
        assertEquals(date, appt.getDate());
        assertEquals(time, appt.getTime());
        assertEquals("Vacunación", appt.getReason());
        assertEquals("Dra. Ríos", appt.getVeterinarian());
    }
}

class InvoiceLineItemTest {

    @Test
    void defaultConstructorShouldCreateEmptyItem() {
        InvoiceLineItem item = new InvoiceLineItem();
        assertNull(item.getId());
        assertNull(item.getType());
        assertNull(item.getDescription());
        assertNull(item.getQuantity());
        assertNull(item.getUnitPrice());
        assertNull(item.getLineTotal());
    }

    @Test
    void fullConstructorShouldSetAllFields() {
        InvoiceLineItem item = new InvoiceLineItem(
                1L, InvoiceLineItemType.MEDICATION, "Antibiótico", 2,
                new BigDecimal("7500"), new BigDecimal("15000"));

        assertEquals(1L, item.getId());
        assertEquals(InvoiceLineItemType.MEDICATION, item.getType());
        assertEquals("Antibiótico", item.getDescription());
        assertEquals(2, item.getQuantity());
        assertEquals(new BigDecimal("7500"), item.getUnitPrice());
        assertEquals(new BigDecimal("15000"), item.getLineTotal());
    }

    @Test
    void settersShouldUpdateAllFields() {
        InvoiceLineItem item = new InvoiceLineItem();

        item.setId(2L);
        item.setType(InvoiceLineItemType.ADDITIONAL_CHARGE);
        item.setDescription("Cargo adicional");
        item.setQuantity(1);
        item.setUnitPrice(new BigDecimal("5000"));
        item.setLineTotal(new BigDecimal("5000"));

        assertEquals(2L, item.getId());
        assertEquals(InvoiceLineItemType.ADDITIONAL_CHARGE, item.getType());
        assertEquals("Cargo adicional", item.getDescription());
        assertEquals(1, item.getQuantity());
        assertEquals(new BigDecimal("5000"), item.getUnitPrice());
        assertEquals(new BigDecimal("5000"), item.getLineTotal());
    }
}