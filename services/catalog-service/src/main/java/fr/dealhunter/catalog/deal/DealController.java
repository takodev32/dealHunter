package fr.dealhunter.catalog.deal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/deals")
public class DealController {

    private final DealService service;

    public DealController(DealService service) {
        this.service = service;
    }

    @GetMapping
    public Page<DealResponse> search(@RequestParam(required = false) String category,
                                     @PageableDefault(size = 24, sort = "discountPercent",
                                             direction = Sort.Direction.DESC) Pageable pageable) {
        return service.search(category, pageable);
    }

    @GetMapping("/top")
    public List<DealResponse> top() {
        return service.topDeals();
    }

    @GetMapping("/{id}")
    public DealResponse get(@PathVariable UUID id) {
        return service.get(id);
    }
}
