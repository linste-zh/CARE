package linstezh.businessLogicObjects.ActiveExperiment;

public enum EvalResponse {
    YES,
    NO,
    NULL;

    @Override
    public String toString() {
        return switch (this.ordinal()) {
            case 0 -> "yes";
            case 1 -> "no";
            case 2 -> "NA";
            default -> null;
        };
    }

    public static EvalResponse fromString(String str){
        return switch (str.toUpperCase()) {
            case "YES" -> EvalResponse.YES;
            case "NO" -> EvalResponse.NO;
            case "NULL", "NA" -> EvalResponse.NULL;
            default -> null;
        };
    }
}
