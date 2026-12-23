package edu.sst.campusequipmentlending.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiRootController {
  @GetMapping("/")
  public Map<String, String> index() {
    return Map.of(
        "message", "Campus Equipment Lending API",
        "profiles", "/api/profiles",
        "listings", "/api/listings");
  }
}
