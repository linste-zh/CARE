package linstezh.businessLogicObjects.ActiveExperiment;

import linstezh.businessLogicObjects.Item.ExperimentItem;

public class ParticipantEvalResponse {
    private ExperimentItem item;
    private Participant participant;
    private EvalType providedEvaluation;
    private Integer evalScore;

    public ParticipantEvalResponse(ExperimentItem item, Participant participant, EvalType eval){
        this.item = item;
        this.participant = participant;
        this.providedEvaluation = eval;
    }

    public ExperimentItem getItem() {
        return item;
    }

    public void setItem(ExperimentItem item) {
        this.item = item;
    }

    public Participant getParticipant() {
        return participant;
    }

    public void setParticipant(Participant participant) {
        this.participant = participant;
    }

    public EvalType getProvidedEvaluation() {
        return providedEvaluation;
    }

    public void setProvidedEvaluation(EvalType providedEvaluation) {
        this.providedEvaluation = providedEvaluation;
    }

    public Integer getEvalScore() {
        return evalScore;
    }

    public void setEvalScore(int evalScore) {
        this.evalScore = evalScore;
    }

    public int calculateEvalScore() {
        return providedEvaluation == item.getCorrectEvaluation() ? 1 : 0;
    }
}
