package org.example.carservice.defect.repository;

import org.example.carservice.defect.entity.InspectionPart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Репозиторий Spring Data JPA для таблицы {@code inspection_parts}.
 */
public interface InspectionPartRepository extends JpaRepository<InspectionPart, Integer> {

    /** @return все позиции дефектовки в обратном порядке добавления */
    List<InspectionPart> findAllByOrderByIdDesc();

    /** @return позиции с указанной срочностью, отсортированные по убыванию износа */
    List<InspectionPart> findByReplacementUrgencyOrderByMeasuredWearPctDesc(String urgency);

    /**
     * Возвращает все позиции дефектовочной ведомости конкретного осмотра.
     *
     * @param inspectionId идентификатор диагностического осмотра
     * @return список позиций дефектовки по убыванию износа
     */
    List<InspectionPart> findByInspectionIdOrderByMeasuredWearPctDesc(Integer inspectionId);
}
