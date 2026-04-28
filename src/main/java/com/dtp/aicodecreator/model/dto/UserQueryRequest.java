package com.dtp.aicodecreator.model.dto;

import com.dtp.aicodecreator.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
public class UserQueryRequest extends PageRequest implements Serializable {

    private Long id;

    private String userAccount;

    private String userName;

    private String userRole;

    @Serial
    private static final long serialVersionUID = 1L;
}
