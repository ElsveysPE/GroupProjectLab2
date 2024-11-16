package org.elsveys.service.mongo;

import org.elsveys.document.UAL;
import org.elsveys.repository.mongo.UALRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UALService {
    private final UALRepository UALRepository;
    public UALService(UALRepository UALRepository){this.UALRepository = UALRepository;}
    public List<UAL> getUALbyUserId(Integer userId){
        return UALRepository.findByUserId(userId);
    }
    public UAL createUAL(UAL ual){
        return UALRepository.save(ual);
    }
}
