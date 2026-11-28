import type {TransactionDraft} from "../types/transactionDraft.tsx";

type Props = {
    rows: TransactionDraft[];
    onChange?: (index: number, draft: Partial<TransactionDraft>) => void;
};

export default function TransactionDraftTable({
                                                  rows,
                                                  onChange,
                                              }: Props) {
    return (
        <div className="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Description</th>
                    <th>Date</th>
                    <th>Amount</th>
                    <th>Category</th>
                </tr>
                </thead>
                <tbody>
                {rows.map((draft, index) => (
                    <tr key={`${draft.date}-${draft.description}-${index}`}>
                        <td>{draft.description}</td>
                        <td>{draft.date}</td>
                        <td>{draft.amount}</td>
                        <td>
                            <input
                                value={draft.category ?? ""}
                                onChange={event =>
                                    onChange(
                                        index, {category: event.target.value || null}
                                    )
                                }
                                aria-label={`Category for ${draft.description}`}
                            />
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
}