package com.roboiqoption.demo;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    private TextView saldo, lucro, status, sinal, historico;
    private EditText entrada, stop, meta, payout, gales;
    private double saldoAtual = 100.0;
    private double resultado = 0.0;
    private double valorEntrada = 2.0;
    private int nivelGale = 0;
    private int maxGales = 8;
    private boolean ligado = false;
    private final double MULTIPLICADOR_GALE = 2.2;
    private final Handler handler = new Handler();
    private final Random random = new Random();

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        montarTela();
        atualizar();
    }

    private TextView texto(String s, int tamanho) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(tamanho);
        t.setTextColor(Color.WHITE);
        t.setPadding(8, 8, 8, 8);
        return t;
    }

    private EditText campo(String dica, String valor) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(dica);
        e.setText(valor);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.LTGRAY);
        e.setPadding(12, 4, 12, 4);
        return e;
    }

    private Button botao(String nome, int cor, Runnable acao) {
        Button b = new Button(this);
        b.setText(nome);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(cor));
        b.setOnClickListener(v -> acao.run());
        return b;
    }

    private void montarTela() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout tela = new LinearLayout(this);
        tela.setOrientation(LinearLayout.VERTICAL);
        tela.setPadding(16, 16, 16, 16);
        tela.setBackgroundColor(Color.rgb(18, 22, 32));

        scroll.addView(tela);
        setContentView(scroll);

        TextView titulo = texto("ROBO IQ OPTION DEMO", 23);
        titulo.setGravity(Gravity.CENTER);
        tela.addView(titulo);

        tela.addView(texto("SALDO E RESULTADO", 18));

        saldo = texto("Saldo: R$ 100,00", 20);
        lucro = texto("Resultado: R$ 0,00", 18);
        tela.addView(saldo);
        tela.addView(lucro);

        status = texto("Status: DESLIGADO", 17);
        sinal = texto("Sinal: aguardando análise", 18);
        tela.addView(status);
        tela.addView(sinal);

        tela.addView(texto("CONFIGURAÇÕES", 18));

        entrada = campo("Entrada inicial (R$)", "2");
        stop = campo("STOP em reais", "20");
        meta = campo("Meta de lucro em reais", "20");
        payout = campo("Payout mínimo (%)", "80");
        gales = campo("Quantidade máxima de Gales", "8");

        tela.addView(entrada);
        tela.addView(stop);
        tela.addView(meta);
        tela.addView(payout);
        tela.addView(gales);

        tela.addView(botao("LIGAR ROBÔ DEMO", Color.rgb(0, 140, 80), () -> ligar()));
        tela.addView(botao("DESLIGAR", Color.rgb(180, 110, 0), () -> desligar()));
        tela.addView(botao("EMERGÊNCIA", Color.RED, () -> emergencia()));

        tela.addView(texto("TESTE DE SINAIS", 18));
        tela.addView(botao("ANALISAR CANDLES SIMULADOS", Color.rgb(45, 90, 170), () -> analisar()));

        LinearLayout linha = new LinearLayout(this);
        linha.setOrientation(LinearLayout.HORIZONTAL);

        Button call = botao("CALL", Color.rgb(0, 140, 80), () -> operar("CALL"));
        Button put = botao("PUT", Color.rgb(190, 50, 50), () -> operar("PUT"));

        linha.addView(call, new LinearLayout.LayoutParams(0, -2, 1));
        linha.addView(put, new LinearLayout.LayoutParams(0, -2, 1));
        tela.addView(linha);

        tela.addView(botao("ZERAR DEMONSTRAÇÃO", Color.DKGRAY, () -> resetar()));

        tela.addView(texto("HISTÓRICO", 18));
        historico = texto("Nenhuma operação.", 14);
        tela.addView(historico);
    }

    private double numero(EditText campo, double padrao) {
        try {
            return Double.parseDouble(campo.getText().toString().replace(",", "."));
        } catch (Exception e) {
            return padrao;
        }
    }

    private void ligar() {
        valorEntrada = numero(entrada, 2);
        maxGales = (int) numero(gales, 8);

        if (valorEntrada <= 0 || maxGales < 0) {
            Toast.makeText(this, "Confira as configurações.", Toast.LENGTH_SHORT).show();
            return;
        }

        ligado = true;
        status.setText("Status: DEMO LIGADO");
        Toast.makeText(this, "Simulação iniciada.", Toast.LENGTH_SHORT).show();
    }

    private void desligar() {
        ligado = false;
        status.setText("Status: DESLIGADO");
    }

    private void emergencia() {
        ligado = false;
        nivelGale = 0;
        status.setText("EMERGÊNCIA ATIVADA");
        sinal.setText("Operações interrompidas.");
    }

    private void analisar() {
        // Gera candles fictícios. Não consulta o mercado.
        int alta = 0;
        int baixa = 0;

        for (int i = 0; i < 21; i++) {
            if (random.nextBoolean()) alta++;
            else baixa++;
        }

        String tendencia = alta > baixa ? "CALL" : "PUT";
        sinal.setText("Tendência simulada: " + tendencia
                + "\nCandles fictícios: " + alta + " alta / " + baixa + " baixa");
    }

    private void operar(String direcao) {
        if (!ligado) {
            Toast.makeText(this, "Ligue o modo DEMO primeiro.", Toast.LENGTH_SHORT).show();
            return;
        }

        double minimoPayout = numero(payout, 80);
        if (minimoPayout < 0 || minimoPayout > 100) {
            Toast.makeText(this, "Payout inválido.", Toast.LENGTH_SHORT).show();
            return;
        }

        double valor = valorEntrada * Math.pow(MULTIPLICADOR_GALE, nivelGale);

        if (valor > saldoAtual) {
            sinal.setText("Saldo insuficiente para esta simulação.");
            return;
        }

        sinal.setText("Simulando " + direcao + " de R$ "
                + String.format(Locale.US, "%.2f", valor) + "...");

        handler.postDelayed(() -> {
            if (!ligado) return;

            // Resultado aleatório apenas para testar a interface.
            boolean venceu = random.nextBoolean();
            double pagamento = numero(payout, 80) / 100.0;

            if (venceu) {
                double ganho = valor * pagamento;
                saldoAtual += ganho;
                resultado += ganho;
                nivelGale = 0;
                registrar(direcao + " - WIN: +R$ " + formatar(ganho));
            } else {
                saldoAtual -= valor;
                resultado -= valor;

                if (nivelGale < maxGales) {
                    nivelGale++;
                } else {
                    nivelGale = 0;
                }

                registrar(direcao + " - LOSS: -R$ " + formatar(valor));
            }

            atualizar();
            verificarLimites();

        }, 1800);
    }

    private void verificarLimites() {
        double limiteStop = numero(stop, 20);
        double limiteMeta = numero(meta, 20);

        if (resultado <= -Math.abs(limiteStop)) {
            desligar();
            sinal.setText("STOP atingido. Robô desligado.");
        } else if (resultado >= Math.abs(limiteMeta)) {
            desligar();
            sinal.setText("META atingida. Robô desligado.");
        }
    }

    private void registrar(String texto) {
        historico.setText(texto + "\n" + historico.getText());
    }

    private String formatar(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private void atualizar() {
        if (saldo != null) saldo.setText("Saldo: R$ " + formatar(saldoAtual));
        if (lucro != null) lucro.setText("Resultado: R$ " + formatar(resultado));
        if (status != null) status.setText("Status: " + (ligado ? "DEMO LIGADO" : "DESLIGADO"));
    }

    private void resetar() {
        ligado = false;
        saldoAtual = 100;
        resultado = 0;
        nivelGale = 0;
        historico.setText("Nenhuma operação.");
        sinal.setText("Sinal: aguardando análise");
        atualizar();
    }
          }
