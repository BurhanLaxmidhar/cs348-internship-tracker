/*
 * AI Usage:
 * Claude (claude.ai) was used in this project to assist with:
 * - Setting up the Spring Boot project structure
 * - Writing and debugging JPA repository methods
 * - Implementing Thymeleaf form bindings
 * - Adding transaction annotations and choosing isolation levels
 * - Creating database indexes
 * All AI-generated code was reviewed, tested, and modified by the author - Burhan Laxmidhar using content learned from
 * lectures and online sources that provided documentation for JPA, Spring Boot and MySQL.
 */

package com.example.demo.controller;

import com.example.demo.model.Application;
import com.example.demo.model.Company;
import com.example.demo.repository.ApplicationRepository;
import com.example.demo.repository.CompanyRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ApplicationController {

    @Autowired
    private ApplicationRepository repo;

    @Autowired
    private CompanyRepository companyRepo;

    // Home page — lists all applications
    @Transactional(isolation = Isolation.READ_COMMITTED, readOnly = true)
    @GetMapping("/")
    public String viewHome(Model model) {
        model.addAttribute("applications", repo.findAll());
        return "index";
    }

    // Show blank add form — loads companies from DB for dropdown (Stage 2c)
    @Transactional(isolation = Isolation.READ_COMMITTED, readOnly = true)
    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("editApp", new Application());
        model.addAttribute("companies", companyRepo.findAll());
        return "form";
    }

    // Save (insert or update)
    // companyId comes from the dropdown as a plain request param
    // because Thymeleaf can't auto-bind a related entity by ID
    @Transactional(isolation = Isolation.SERIALIZABLE)
    @PostMapping("/save")
    public String saveApp(@ModelAttribute Application app,
                          @RequestParam Integer companyId) {
        Company company = companyRepo.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid company id: " + companyId));
        app.setCompany(company);
        repo.save(app);
        return "redirect:/";
    }

    // Edit form — REPEATABLE READ ensures the data doesn't change while loading the form
    @Transactional(isolation = Isolation.REPEATABLE_READ, readOnly = true)
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        Application app = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid application id: " + id));
        model.addAttribute("editApp", app);
        model.addAttribute("companies", companyRepo.findAll());
        model.addAttribute("selectedCompanyId", app.getCompany() != null ? app.getCompany().getId() : null);
        model.addAttribute("dateAppliedStr", app.getDateApplied() != null ? app.getDateApplied().toString() : "");
        return "form";
    }

    // Delete — SERIALIZABLE ensures no conflicts when deleting
    @Transactional(isolation = Isolation.SERIALIZABLE)
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        repo.deleteById(id);
        return "redirect:/";
    }

    // Report — REPEATABLE READ ensures consistent results across the report query
    @Transactional(isolation = Isolation.REPEATABLE_READ, readOnly = true)
    @GetMapping("/report")
    public String reportPage(Model model) {
        model.addAttribute("companies", companyRepo.findAll());
        return "report";
    }

    // Generate report — REPEATABLE READ ensures data doesn't shift mid-report
    @Transactional(isolation = Isolation.REPEATABLE_READ, readOnly = true)
    @PostMapping("/report")
    public String generateReport(
            @RequestParam String status,
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) Integer companyId,
            Model model) {

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end   = LocalDate.parse(endDate);

        List<Application> results;

        if (companyId != null) {
            if (status.equals("ALL")) {
                results = repo.findByCompanyIdAndDateAppliedBetween(companyId, start, end);
            } else {
                results = repo.findByCompanyIdAndStatusAndDateAppliedBetween(companyId, status, start, end);
            }
        } else {
            if (status.equals("ALL")) {
                results = repo.findByDateAppliedBetween(start, end);
            } else {
                results = repo.findByStatusAndDateAppliedBetween(status, start, end);
            }
        }

        int    total     = results.size();
        double avgSalary = results.stream()
                .mapToInt(Application::getSalary)
                .average()
                .orElse(0);

        model.addAttribute("results",   results);
        model.addAttribute("total",     total);
        model.addAttribute("avgSalary", String.format("%.2f", avgSalary));
        model.addAttribute("companies", companyRepo.findAll());

        return "report";
    }
}
