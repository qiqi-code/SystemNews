package com.zemic.zos.news.management.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManagerCommand implements Serializable {
    private List<String> managerIds = new ArrayList<>();
}
