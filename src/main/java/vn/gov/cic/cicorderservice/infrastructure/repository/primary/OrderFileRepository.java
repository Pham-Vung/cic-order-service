package vn.gov.cic.cicorderservice.infrastructure.repository.primary;

import org.springframework.data.repository.CrudRepository;
import vn.gov.cic.cicorderservice.domain.entity.primary.OrderFile;

import java.util.Collection;
import java.util.List;

public interface OrderFileRepository extends CrudRepository<OrderFile, Long> {

    List<OrderFile> findAllByIdIn(Collection<Long> ids);
}
