
const app = require('./app');
const { Eureka } = require('eureka-js-client');

const PORT = Number(process.env.PORT) || 8083;
const HOST = 'localhost';

const eurekaClient = new Eureka({
    instance: {
        app: 'MEETING',
        instanceId: `MEETING:${HOST}:${PORT}`,
        hostName: HOST,
        ipAddr: '127.0.0.1',
        status: 'UP',
        port: {
            '$': PORT,
            '@enabled': true
        },
        vipAddress: 'MEETING',
        statusPageUrl: `http://${HOST}:${PORT}/`,
        healthCheckUrl: `http://${HOST}:${PORT}/health`,
        homePageUrl: `http://${HOST}:${PORT}/`,
        dataCenterInfo: {
            '@class': 'com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo',
            name: 'MyOwn'
        }
    },
    eureka: {
        host: process.env.EUREKA_HOST || 'localhost',
        port: Number(process.env.EUREKA_PORT) || 8761,
        servicePath: '/eureka/apps/',
        maxRetries: 5,
        requestRetryDelay: 2000
    }
});

// Démarrage du microservice
const server = app.listen(PORT, () => {
    console.log(`MEETING running on http://${HOST}:${PORT}`);
    console.log(`Swagger UI: http://${HOST}:${PORT}/swagger-ui`);

    // Enregistrement dans Eureka
    eurekaClient.start((error) => {
        if (error) {
            console.error('Eureka registration failed:', error);
        } else {
            console.log('MEETING successfully registered in Eureka');
        }
    });
});

// Arrêt propre
let shuttingDown = false;

function shutdown() {
    if (shuttingDown) return;
    shuttingDown = true;

    console.log('Stopping MEETING microservice...');

    server.close((error) => {
        if (error) {
            console.error('HTTP server shutdown error:', error);
        }
    });

    eurekaClient.stop((error) => {
        if (error) {
            console.error('Eureka shutdown error:', error);
        }

        process.exit(error ? 1 : 0);
    });
}

process.on('SIGINT', shutdown);
process.on('SIGTERM', shutdown);
