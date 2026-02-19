package com.example.demo.controller;

import com.example.demo.service.ClienteService;
import com.example.demo.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.*;

@Controller
@RequestMapping("/informes")
@RequiredArgsConstructor
public class InformeController {

    private final ClienteService clienteService;
    private final ReviewService reviewService;

    // Mostrar pagina de informes
    @GetMapping
    public String mostrarInformes(Model model) {
        model.addAttribute("totalClientes", clienteService.count());
        model.addAttribute("totalReviews", reviewService.count());
        model.addAttribute("promedioValoracion", reviewService.getPromedioValoracion());
        model.addAttribute("activePage", "informes");
        return "informes/dashboard";
    }

    // API para obtener datos de clientes por genero
    @GetMapping("/api/clientes-por-genero")
    @ResponseBody
    public Map<String, Object> getClientesPorGenero() {
        List<Object[]> data = clienteService.countByGenero();
        List<String> labels = new ArrayList<>();
        List<Long> valores = new ArrayList<>();

        for (Object[] row : data) {
            labels.add((String) row[0]);
            valores.add((Long) row[1]);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("data", valores);
        return result;
    }

    // API para obtener datos de reviews por valoracion
    @GetMapping("/api/reviews-por-valoracion")
    @ResponseBody
    public Map<String, Object> getReviewsPorValoracion() {
        List<Object[]> data = reviewService.countByValoracion();

        // Inicializar con todas las estrellas posibles (1-5)
        Map<Integer, Long> valoracionMap = new LinkedHashMap<>();
        for (int i = 1; i <= 5; i++) {
            valoracionMap.put(i, 0L);
        }

        // Llenar con los datos reales
        for (Object[] row : data) {
            Integer valoracion = (Integer) row[0];
            Long count = (Long) row[1];
            valoracionMap.put(valoracion, count);
        }

        List<String> labels = new ArrayList<>();
        List<Long> valores = new ArrayList<>();

        for (Map.Entry<Integer, Long> entry : valoracionMap.entrySet()) {
            labels.add(entry.getKey() + " estrella" + (entry.getKey() > 1 ? "s" : ""));
            valores.add(entry.getValue());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("data", valores);
        return result;
    }

    // API para obtener datos de clientes por franjas de edad
    @GetMapping("/api/clientes-por-edad")
    @ResponseBody
    public Map<String, Object> getClientesPorEdad() {
        List<Object[]> data = clienteService.countByEdadRange();

        // Orden de las franjas de edad
        String[] ordenEdades = {"0-14", "15-24", "25-34", "35-44", "45-54", "55-64", "65+"};
        Map<String, Long> edadMap = new LinkedHashMap<>();
        for (String edad : ordenEdades) {
            edadMap.put(edad, 0L);
        }

        for (Object[] row : data) {
            String franja = (String) row[0];
            Long count = (Long) row[1];
            edadMap.put(franja, count);
        }

        List<String> labels = new ArrayList<>(edadMap.keySet());
        List<Long> valores = new ArrayList<>(edadMap.values());

        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("data", valores);
        return result;
    }

    // API para obtener datos de clientes con/sin intolerancia (grafico libre)
    @GetMapping("/api/clientes-por-intolerancia")
    @ResponseBody
    public Map<String, Object> getClientesPorIntolerancia() {
        List<Object[]> data = clienteService.countByIntolerancia();
        List<String> labels = new ArrayList<>();
        List<Long> valores = new ArrayList<>();

        for (Object[] row : data) {
            Boolean tieneIntolerancia = (Boolean) row[0];
            labels.add(tieneIntolerancia ? "Con intolerancia" : "Sin intolerancia");
            valores.add((Long) row[1]);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("data", valores);
        return result;
    }
}
