package com.miki.digitalequb.dto;

import com.miki.digitalequb.entity.EqubGroup;
import com.miki.digitalequb.entity.EqubMember;
import com.miki.digitalequb.entity.EqubRound;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EqubDetailsResponse {
    private EqubGroup groupInfo;
    private List<EqubMember> members;
    private List<EqubRound> history;
    private boolean hasPaidNextRound; // አዲስ የተጨመረ
}