package com.wiiii.pt.plugins.controller;

import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.entity.nexus.Shoutbox;
import com.wiiii.pt.plugins.service.nexus.IShoutboxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author wiiii
 * @since 2025-07-13
 */
@RestController
@RequestMapping("/v1/nexus/shoutbox")
public class ShoutboxController {


    @Autowired
    private IShoutboxService iShoutboxService;

    @PostMapping("/shout")
    public ResultVO<String> shout(@RequestBody @Validated Shoutbox shoutbox) {
        return iShoutboxService.shout(shoutbox);
    }

}
