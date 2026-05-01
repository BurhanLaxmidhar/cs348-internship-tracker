package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "application")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // ManyToOne relationship — satisfies Stage 2c (dropdown built from DB)
    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    private String position;
    private String status;
    @Column(name = "date_applied")
    private LocalDate dateApplied;
    private int salary;



    // Getters and Setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public void setDateApplied(LocalDate dateApplied) { this.dateApplied = dateApplied; }

    public LocalDate getDateApplied() {
        //System.out.println("DEBUG getDateApplied called: " + dateApplied);
        return dateApplied;
    }

    public int getSalary() { return salary; }
    public void setSalary(int salary) { this.salary = salary; }
}
