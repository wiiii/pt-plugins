package com.wiiii.pt.plugins.controller;

import com.wiiii.pt.plugins.service.nexus.ITorrentsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author wiiii
 * @since 2025-08-17
 */

@RestController
@RequestMapping("/v1/nexus/torrents")
@RequiredArgsConstructor
public class TorrentsController {

    private final ITorrentsService torrentsService;

    @RequestMapping("/calculateTorrentsMoreThan24HNotSeed")
    public String list(){
        torrentsService.calculateTorrentsMoreThan24HNotSeed();
        return "success";
    }

}
