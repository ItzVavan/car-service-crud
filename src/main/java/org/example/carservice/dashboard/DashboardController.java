package org.example.carservice.dashboard;

import org.example.carservice.brand.service.CarBrandService;
import org.example.carservice.car.service.CarService;
import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.compatibility.service.PartCompatibilityService;
import org.example.carservice.defect.service.InspectionPartService;
import org.example.carservice.inspection.service.CarInspectionService;
import org.example.carservice.model.service.CarModelService;
import org.example.carservice.part.service.PartService;
import org.example.carservice.wearnorm.service.WearNormService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Контроллер главной страницы со сводной статистикой по всем 9 таблицам базы данных.
 */
@Controller
public class DashboardController {

    private final CarBrandService brandService;
    private final CarModelService modelService;
    private final CarService carService;
    private final CarInspectionService inspectionService;
    private final PartCategoryService categoryService;
    private final WearNormService wearNormService;
    private final PartService partService;
    private final PartCompatibilityService compatibilityService;
    private final InspectionPartService inspectionPartService;

    public DashboardController(CarBrandService brandService,
                               CarModelService modelService,
                               CarService carService,
                               CarInspectionService inspectionService,
                               PartCategoryService categoryService,
                               WearNormService wearNormService,
                               PartService partService,
                               PartCompatibilityService compatibilityService,
                               InspectionPartService inspectionPartService) {
        this.brandService = brandService;
        this.modelService = modelService;
        this.carService = carService;
        this.inspectionService = inspectionService;
        this.categoryService = categoryService;
        this.wearNormService = wearNormService;
        this.partService = partService;
        this.compatibilityService = compatibilityService;
        this.inspectionPartService = inspectionPartService;
    }

    /**
     * Отображает панель управления с количеством записей и списком критических дефектов.
     *
     * @param model модель представления Thymeleaf
     * @return имя шаблона главной страницы
     */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("activePage", "home");
        model.addAttribute("brandCount", brandService.count());
        model.addAttribute("modelCount", modelService.count());
        model.addAttribute("carCount", carService.count());
        model.addAttribute("inspectionCount", inspectionService.count());
        model.addAttribute("categoryCount", categoryService.count());
        model.addAttribute("wearNormCount", wearNormService.count());
        model.addAttribute("partCount", partService.count());
        model.addAttribute("compatibilityCount", compatibilityService.count());
        model.addAttribute("defectCount", inspectionPartService.count());
        model.addAttribute("criticalDefects", inspectionPartService.findCritical());
        return "index";
    }
}
