package com.example.employeemanager.controller;

import com.example.employeemanager.model.Employee;
import com.example.employeemanager.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }
    @GetMapping("/employees")
public String listEmployees(Model model) {
    model.addAttribute("employees", employeeService.getAllEmployees());
    return "employees/list";
}
@GetMapping("/employees/new")
public String showCreateForm(Model model) {
    model.addAttribute("employee", new Employee());
    return "employees/form";
}
@PostMapping("/employees")
public String saveEmployee(@Valid Employee employee,
                           BindingResult result) {

    if (result.hasErrors()) {
        return "employees/form";
    }

    if (employeeService.emailExists(employee.getEmail())
        && employee.getId() == null) {

    result.rejectValue("email", "duplicate",
            "This email is already registered");
    return "employees/form";
}
    employeeService.saveEmployee(employee);
    return "redirect:/employees";
}
@GetMapping("/employees/edit/{id}")
public String showEditForm(@PathVariable Long id, Model model) {

    Employee employee = employeeService.getEmployeeById(id)
            .orElseThrow(() -> new RuntimeException("Employee not found"));

    model.addAttribute("employee", employee);
    return "employees/form";
}
@GetMapping("/employees/delete/{id}")
public String deleteEmployee(@PathVariable Long id) {
    employeeService.deleteEmployee(id);
    return "redirect:/employees";
}
}