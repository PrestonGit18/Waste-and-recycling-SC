package com.communitywaste;

import my.subangjaya.recycling.Part5Application;

/**
 * Keeps the original Part 5 launch class while opening the integrated Part 4 and Part 5 app.
 * The existing Part 5 MVC classes remain available in the project.
 */
public final class Application {
    private Application() { }

    public static void main(String[] args) {
        Part5Application.main(args);
    }
}
