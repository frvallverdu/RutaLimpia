package cl.duoc.flotaMS.controller;

import cl.duoc.flotaMS.model.Camion;
import cl.duoc.flotaMS.service.CamionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import java.util.List;

@RestController
@RequestMapping("/api/camiones")
public class CamionController {

    private final CamionService camionService;

    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    @GetMapping
    public List<Camion> listarCamiones() {
        return camionService.listarCamiones();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Camion registrarCamion(@RequestBody Camion camion) {
        return camionService.registrarCamion(camion);
    }
    
}