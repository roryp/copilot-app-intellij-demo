package com.contoso.inventory.repo;

import com.contoso.inventory.model.Setting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettingRepository extends JpaRepository<Setting, String> {
}
