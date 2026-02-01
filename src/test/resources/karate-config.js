function fn() {
    return {
        baseUrl: java.lang.System.getProperty('karate.baseUrl', 'http://localhost:8080')
    };
}
