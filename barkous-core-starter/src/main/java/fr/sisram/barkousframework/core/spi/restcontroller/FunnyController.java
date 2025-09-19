package fr.sisram.barkousframework.core.spi.restcontroller;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/funny")
public class FunnyController {

    private List<String> proverbs =
            Arrays.asList(
                    new String[] {
                        "Java is C++ without the guns, clubs and knives - James Gosling",
                        "You are the JDK (Java Development Kit) in my life. I won’t compile without"
                                + " you - Anonymous",
                        "You are my API. I want to know everything about you. - Anonymous",
                        "You are the SEMICOLON to My STATEMENTS; - Anonymous",
                        "My name is L, SLA - SLA !!! ",
                        "I just freaking love java - Anonymous",
                        "Are you an exception? Let me catch you - Anonymous",
                        "When you write a program for Android, you use the Oracle Java tools for"
                            + " everything, and at the very end, you push a button and say, Convert"
                            + " this to Android format - Larry Ellison",
                        "A class, in Java, is where we teach objects how to behave - Richard E."
                                + " Pattis"
                    });

    @GetMapping(value = "/quotes")
    public List<String> getQuotes() {
        Collections.shuffle(proverbs);
        return proverbs;
    }

    @GetMapping(value = "/logo")
    public String getLogo() {
        String logo =
                "                                                                                  "
                    + "                  \n"
                    + "                                                       (                    "
                    + "                        \n"
                    + "                                                       /#                   "
                    + "                        \n"
                    + "                                                       ##                   "
                    + "                        \n"
                    + "                                                     ,##                    "
                    + "                        \n"
                    + "                                                   *##/                     "
                    + "                        \n"
                    + "                                                ,###*         ,             "
                    + "                        \n"
                    + "                                             *####      *#(                 "
                    + "                        \n"
                    + "                                          ,####     (##/                    "
                    + "                        \n"
                    + "                                        *###(     ###.                      "
                    + "                        \n"
                    + "                                       ,###.     ###                        "
                    + "                        \n"
                    + "                                        ###     .####                       "
                    + "                        \n"
                    + "                                         ##/     /####*                     "
                    + "                        \n"
                    + "                                           ##      #####                    "
                    + "                        \n"
                    + "                                             *(     ,##(                    "
                    + "                        \n"
                    + "                                                    *#.          ,*/*,      "
                    + "                        \n"
                    + "                               /#(/                                  .((,   "
                    + "                        \n"
                    + "                              /##((###((((((((((########/*.           /(#   "
                    + "                        \n"
                    + "                                                                     /(#    "
                    + "                        \n"
                    + "                                  ,#(,                 .*/         (#,      "
                    + "                        \n"
                    + "                                    .*(###((((((((###(/*,     .*,           "
                    + "                        \n"
                    + "                                                                            "
                    + "                        \n"
                    + "                                    /((((/*,.   ..,/((#(*                   "
                    + "                        \n"
                    + "                                ..     ,/(###((((####/*.                    "
                    + "                        \n"
                    + "                         ((#                                         #      "
                    + "                        \n"
                    + "                        /#((((#((/*,.                  ..,*//(##(,      /   "
                    + "                        \n"
                    + "                                         .........               ./##(.     "
                    + "                        \n"
                    + "                                     .*/(################(/*.               "
                    + "                        \n"
                    + "                                                                            "
                    + "                        \n"
                    + "                         .***                                               "
                    + "                        \n"
                    + "                         ,###                                               "
                    + "                        \n"
                    + "                         ,###      ..,,.                        ..,.        "
                    + "                        \n"
                    + "                         ,###   ###,..(###(  .###     .###   #%/,.,####.    "
                    + "                        \n"
                    + "                         ,###           ###   *##(    /##,           ###    "
                    + "                        \n"
                    + "                         ,###    .#########    (##/  .###     *#########    "
                    + "                        \n"
                    + "                         ,###  /##*     ###     ###, ###    ###.     ###    "
                    + "                        \n"
                    + "                         ,###  (##*    ,###      ######     ###     /###    "
                    + "                        \n"
                    + "                         *###   /######..##      ,####       ######( (##    "
                    + "                        \n"
                    + "                        *###      ";
        return logo;
    }
}
