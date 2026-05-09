import express from 'express';
import cors from 'cors';
import swaggerUi from 'swagger-ui-express';
import { openApiSpec } from './config/openapi.js';
import bicicletasRouter from './routes/bicicletas.js';
import viagensRouter from './routes/viagens.js';
import estacoesRouter from './routes/estacoes.js';
import weatherwiseRouter from './routes/weatherwise.js';
import { errorHandler } from './middleware/errorHandler.js';
import { AppError } from './utils/errors.js';

export function createApp() {
  const app = express();
  app.use(cors());
  app.use(express.json());

  app.use('/api-docs', swaggerUi.serve, swaggerUi.setup(openApiSpec));

  app.use('/api/bicicletas', bicicletasRouter);
  app.use('/api/viagens', viagensRouter);
  app.use('/api/estacoes', estacoesRouter);
  app.use('/api/weatherwise', weatherwiseRouter);

  app.use((req, res, next) => {
    next(new AppError(`Rota não encontrada: ${req.method} ${req.path}`, 404));
  });

  app.use(errorHandler);
  return app;
}
