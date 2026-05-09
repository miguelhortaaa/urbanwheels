import { Router } from 'express';
import * as weatherWiseService from '../services/weatherWiseService.js';

const router = Router();

router.get('/previsao', async (req, res, next) => {
  try {
    const latitude = Number(req.query.latitude);
    const longitude = Number(req.query.longitude);
    let data = req.query.data;
    if (data == null || data === '') {
      data = new Date().toISOString().slice(0, 10);
    }
    const previsao = await weatherWiseService.getPrevisaoPorLocalizacaoEData(
      latitude,
      longitude,
      data
    );
    res.json(previsao);
  } catch (e) {
    next(e);
  }
});

router.get('/test', async (req, res, next) => {
  try {
    const previsao = await weatherWiseService.getPrevisaoPorLocalizacaoEData(
      10.0,
      10.0,
      new Date().toISOString().slice(0, 10)
    );
    res.json({
      mensagem: `WeatherWise está funcionando! Previsão: ${previsao.condicao}, ${previsao.temperatura}°C`,
    });
  } catch (e) {
    res.json({ mensagem: `Erro no teste: ${e.message}` });
  }
});

export default router;
