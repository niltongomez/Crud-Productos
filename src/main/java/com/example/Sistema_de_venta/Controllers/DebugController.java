package com.example.Sistema_de_venta.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

@RestController
@RequestMapping("/debug")
public class DebugController {

    @Autowired
    private RequestMappingHandlerMapping mapping;

    @GetMapping(value = "/mappings", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> showMappings() {
        StringBuilder sb = new StringBuilder();
        mapping.getHandlerMethods().forEach((info, method) -> {
            sb.append(info.getPatternsCondition().getPatterns())
              .append(" -> ")
              .append(method.getMethod().toGenericString())
              .append('\n');
        });
        return ResponseEntity.ok(sb.toString());
    }
}
